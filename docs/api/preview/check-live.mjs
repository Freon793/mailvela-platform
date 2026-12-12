// Compare the published implementation with the operations marked implemented in the design.
import assert from 'node:assert/strict'
import { readFile } from 'node:fs/promises'

const contracts = await Promise.all(['user', 'admin'].map(async name =>
  JSON.parse(await readFile(new URL('../dist/' + name + '.json', import.meta.url), 'utf8'))))
const url = process.argv[2] ?? 'http://127.0.0.1:18080/api/openapi'
const response = await fetch(url)
assert.ok(response.ok, '无法读取运行时文档，HTTP ' + response.status)
const live = await response.json()

function resolve(doc, node) {
  if (!node?.$ref) return node
  assert.ok(node.$ref.startsWith('#/'), '请先构建单文件文档')
  return node.$ref.slice(2).split('/').reduce((value, key) => value[key.replaceAll('~1', '/').replaceAll('~0', '~')], doc)
}

// Compare wire types and constraints, allowing descriptions and examples to change independently.
function shape(doc, node, parents = new Set()) {
  if (node === null || typeof node !== 'object') return node
  if (Array.isArray(node)) return node.map(value => shape(doc, value, parents))
  if (node.$ref) {
    if (parents.has(node.$ref)) return node.$ref
    return shape(doc, resolve(doc, node), new Set([...parents, node.$ref]))
  }
  const result = {}
  for (const [key, value] of Object.entries(node)) {
    if (['description', 'title', 'example', 'examples', 'externalDocs'].includes(key)) continue
    if (key === 'properties') {
      result[key] = Object.fromEntries(Object.entries(value).map(([name, field]) => [name, shape(doc, field, parents)]))
    } else {
      result[key] = key === 'required' && Array.isArray(value) ? [...value].sort() : shape(doc, value, parents)
    }
  }
  return result
}

function content(doc, body) {
  return Object.fromEntries(Object.entries(body?.content ?? {}).map(([media, value]) => [media, shape(doc, value.schema)]))
}

const actual = new Set(Object.entries(live.paths).flatMap(([path, item]) =>
  Object.keys(item).filter(key => ['get', 'post', 'put', 'patch', 'delete', 'head', 'options'].includes(key)).map(method => method + ' ' + path)))
for (const doc of contracts) {
  for (const [path, item] of Object.entries(doc.paths)) {
    for (const [method, op] of Object.entries(item)) {
      if (op['x-status'] !== 'implemented') continue
      const route = doc.servers[0].url + path
      const key = method + ' ' + route
      assert.ok(actual.delete(key), '缺少已实现的契约操作 ' + key)
      const impl = live.paths[route][method]
      assert.equal(impl.operationId, op.operationId, key)
      assert.deepEqual(impl.security ?? live.security ?? [], op.security ?? doc.security ?? [], key + ' security')
      assert.equal(!!impl.requestBody?.required, !!op.requestBody?.required, key + ' body required')
      assert.deepEqual(content(live, impl.requestBody), content(doc, op.requestBody), key + ' request')
      assert.deepEqual(Object.keys(impl.responses).sort(), Object.keys(op.responses).sort(), key + ' statuses')
      for (const [status, value] of Object.entries(op.responses)) {
        const expected = resolve(doc, value)
        const served = resolve(live, impl.responses[status])
        assert.deepEqual(content(live, served), content(doc, expected), key + ' response ' + status)
        assert.deepEqual(Object.keys(served.headers ?? {}).sort(), Object.keys(expected.headers ?? {}).sort(), key + ' headers')
      }
      console.log('一致', key)
    }
  }
}
assert.equal(actual.size, 0, '存在未登记为 implemented 的接口：' + [...actual].join(', '))
