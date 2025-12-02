FROM python:3.13-slim

WORKDIR /code

RUN apt-get update && apt-get install -y \
    gcc \
    libpq-dev \
    && rm -rf /var/lib/apt/lists/*

COPY config/requirements.txt /code/config/requirements.txt
RUN pip install --no-cache-dir -r /code/config/requirements.txt

COPY . .

VOLUME /code/logs

EXPOSE 8000

# --- HIER ZIT DE FIX ---
# 1. Zet PYTHONPATH op /code/app zodat hij imports als 'domain.xxx' snapt
ENV PYTHONPATH=/code/app

# 2. Omdat PYTHONPATH nu in 'app' kijkt, vindt hij 'main.py' direct.
# Dus "main:app" is correct (mits main.py direct in de map 'app' staat).
CMD ["uvicorn", "main:app", "--host", "0.0.0.0", "--port", "8000"]