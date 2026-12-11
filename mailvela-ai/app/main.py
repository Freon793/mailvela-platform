from fastapi import FastAPI

app = FastAPI(title="MailVela AI")


@app.get("/health")
def health() -> dict[str, str]:
    return {"status": "UP"}
