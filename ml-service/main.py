from fastapi import FastAPI

app = FastAPI(title="LISS-4 ML Service")

@app.get("/health")
def health():
    return {
        "status": "OK",
        "service": "fastapi"
    }

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)
