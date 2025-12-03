# ASCII Converter Backend

Python backend for faster image-to-ASCII conversion.

## Setup

1. Install Python 3.8 or higher
2. Create a virtual environment:
   ```bash
   python -m venv venv
   ```

3. Activate the virtual environment:
   - Windows: `venv\Scripts\activate`
   - Linux/Mac: `source venv/bin/activate`

4. Install dependencies:
   ```bash
   pip install -r requirements.txt
   ```

## Running the Server

```bash
python app.py
```

The server will start on `http://localhost:5000`

## API Endpoints

### POST /convert
Converts an image to ASCII art.

**Request Body:**
```json
{
  "image": "data:image/png;base64,...",
  "width": 100,
  "contrast": 1.0,
  "charSet": "standard",
  "colorMode": "bw",
  "prideStyle": "horizontal",
  "effect": "none",
  "customColors": []
}
```

**Response:**
```json
{
  "success": true,
  "ascii": [
    [{"char": " ", "color": null}, ...],
    ...
  ]
}
```

### GET /health
Health check endpoint.

**Response:**
```json
{
  "status": "ok"
}
```
