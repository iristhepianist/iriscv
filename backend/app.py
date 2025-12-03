from flask import Flask, request, jsonify
from flask_cors import CORS
from PIL import Image
import io
import base64
import numpy as np

app = Flask(__name__)
CORS(app)

CHAR_SETS = {
    'standard': ' .:-=+*#%@',
    'detailed': ' .\':;,^-~"+<>i!lI?/\\|()1{}[]rcvunxzjftLCJUYXZO0Qoahkbdpqwm*WMB8&%$#@',
    'simple': ' .,;+#@',
    'blocks': ' ░▒▓█',
    'unicode': ' ⌊⌋⌉⌈‱⁝‼⌂⁒⁊⏕$฿₩₢௹৲₵ϐὥὟἿ⩲⩯⩨⩥⩞⩣⩄⨷⨨⨝⨕⨅⨈⨉⨆⋱⋳⋰⋮⋯⋟⋜⋛⋘⊳⊴⊠⊬⊮⊫∵∰∯ↂↈ∑∎∏∐ⅻⅸⅴⅫⁱ⁵⅔⅚■◻□◪◩◘⌌⌜◭◬◿◺◴◷◳◨◢◣◤◥◝◟◞◗◒▽▼◈◌●▴◄►◅▷▰⇿▤▪▫▯▮▦▣▥▨▬▭⇻⇺⇶⇯⇬⇫⇮⇱⇵⇷⇸⇼⇪'
}

PRIDE_FLAGS = {
    'pride': ['#E40303', '#FF8C00', '#FFED00', '#008026', '#24408E', '#732982'],
    'trans': ['#5BCEFA', '#F5A9B8', '#FFFFFF', '#F5A9B8', '#5BCEFA'],
    'bi': ['#D60270', '#D60270', '#9B4F96', '#0038A8', '#0038A8'],
    'pan': ['#FF218C', '#FFD800', '#21B1FF'],
    'lesbian': ['#D62900', '#FF9B56', '#FFFFFF', '#D462A6', '#A40062'],
    'nonbinary': ['#FFF430', '#FFFFFF', '#9C59D1', '#2C2C2C'],
    'ace': ['#000000', '#A3A3A3', '#FFFFFF', '#800080'],
    'aro': ['#3DA542', '#A7D379', '#FFFFFF', '#A9A9A9', '#000000']
}

def apply_effect(img_array, effect):
    if effect == 'blur':
        from scipy.ndimage import gaussian_filter
        for i in range(3):
            img_array[:,:,i] = gaussian_filter(img_array[:,:,i], sigma=1)
    elif effect == 'sharpen':
        from scipy.ndimage import convolve
        kernel = np.array([[0, -1, 0], [-1, 5, -1], [0, -1, 0]])
        for i in range(3):
            img_array[:,:,i] = convolve(img_array[:,:,i], kernel)
    elif effect == 'edge':
        gray = np.mean(img_array, axis=2)
        edges = (gray > 128).astype(np.uint8) * 255
        img_array = np.stack([edges, edges, edges], axis=2)
    elif effect == 'invert':
        img_array = 255 - img_array
    elif effect == 'sepia':
        sepia_filter = np.array([[0.393, 0.769, 0.189],
                                  [0.349, 0.686, 0.168],
                                  [0.272, 0.534, 0.131]])
        img_array = np.clip(img_array @ sepia_filter.T, 0, 255)
    return img_array.astype(np.uint8)

def get_stripe_color(x, y, width, height, style, colors):
    if style == 'horizontal':
        idx = int((y / height) * len(colors))
        return colors[min(idx, len(colors) - 1)]
    elif style == 'vertical':
        idx = int((x / width) * len(colors))
        return colors[min(idx, len(colors) - 1)]
    elif style == 'diagonal':
        idx = int(((x + y) / (width + height)) * len(colors))
        return colors[min(idx, len(colors) - 1)]
    elif style == 'wave':
        wave = np.sin((x / width) * np.pi * 4 + (y / height) * np.pi * 2)
        idx = int(((wave + 1) / 2) * (len(colors) - 1))
        return colors[idx]
    elif style == 'gradient':
        centerX = width / 2
        centerY = height / 2
        maxDist = np.sqrt(centerX * centerX + centerY * centerY)
        dist = np.sqrt((x - centerX) ** 2 + (y - centerY) ** 2)
        idx = int((dist / maxDist) * (len(colors) - 1))
        return colors[min(idx, len(colors) - 1)]
    elif style == 'checkerboard':
        checkSize = max(1, int(width / (len(colors) * 4)))
        checkX = int(x / checkSize)
        checkY = int(y / checkSize)
        idx = (checkX + checkY) % len(colors)
        return colors[idx]
    elif style == 'spiral':
        centerX = width / 2
        centerY = height / 2
        angle = np.arctan2(y - centerY, x - centerX)
        dist = np.sqrt((x - centerX) ** 2 + (y - centerY) ** 2)
        idx = int((angle + np.pi + dist * 0.1) / (2 * np.pi / len(colors))) % len(colors)
        return colors[idx]
    elif style == 'zigzag':
        zigzag = abs(((x + y) % (width / 2)) - (width / 4))
        idx = int((zigzag / (width / 4)) * (len(colors) - 1))
        return colors[min(idx, len(colors) - 1)]
    elif style == 'concentric':
        centerX = width / 2
        centerY = height / 2
        dist = np.sqrt((x - centerX) ** 2 + (y - centerY) ** 2)
        idx = int(dist / 10) % len(colors)
        return colors[idx]
    elif style == 'diamond':
        centerX = width / 2
        centerY = height / 2
        dist = abs(x - centerX) + abs(y - centerY)
        idx = int(dist / 10) % len(colors)
        return colors[idx]
    elif style == 'rays':
        centerX = width / 2
        centerY = height / 2
        angle = np.arctan2(y - centerY, x - centerX)
        idx = int((angle + np.pi) / (2 * np.pi / (len(colors) * 2))) % len(colors)
        return colors[idx]
    elif style == 'sinwave':
        wave = np.sin((x / width) * np.pi * 6) * (height / 4) + (height / 2)
        dist = abs(y - wave)
        idx = int(dist / 5) % len(colors)
        return colors[idx]
    elif style == 'plaid':
        gridSize = int(width / (len(colors) * 2))
        xIndex = int(x / gridSize) % len(colors)
        yIndex = int(y / gridSize) % len(colors)
        idx = (xIndex + yIndex) % len(colors)
        return colors[idx]
    elif style == 'fade':
        blend = y / height
        idx = min(len(colors) - 2, int(blend * (len(colors) - 1)))
        localBlend = (blend * (len(colors) - 1)) - idx
        c1 = colors[idx]
        c2 = colors[idx + 1]
        r1, g1, b1 = int(c1[1:3], 16), int(c1[3:5], 16), int(c1[5:7], 16)
        r2, g2, b2 = int(c2[1:3], 16), int(c2[3:5], 16), int(c2[5:7], 16)
        rr = int(r1 + (r2 - r1) * localBlend)
        gg = int(g1 + (g2 - g1) * localBlend)
        bb = int(b1 + (b2 - b1) * localBlend)
        return f'#{rr:02x}{gg:02x}{bb:02x}'
    elif style == 'noise':
        hash_val = ((x * 374761393) + (y * 668265263)) & 0x7fffffff
        idx = hash_val % len(colors)
        return colors[idx]
    return colors[0]

@app.route('/convert', methods=['POST'])
def convert_to_ascii():
    try:
        data = request.json
        
        image_data = data['image'].split(',')[1]
        img_bytes = base64.b64decode(image_data)
        img = Image.open(io.BytesIO(img_bytes)).convert('RGB')
        
        width = int(data.get('width', 100))
        contrast = float(data.get('contrast', 1.0))
        char_set = data.get('charSet', 'standard')
        color_mode = data.get('colorMode', 'bw')
        pride_style = data.get('prideStyle', 'horizontal')
        effect = data.get('effect', 'none')
        custom_colors = data.get('customColors', [])
        
        chars = CHAR_SETS.get(char_set, CHAR_SETS['standard'])
        
        aspect_ratio = img.height / img.width
        height = int(width * aspect_ratio * 0.5)
        
        img = img.resize((width, height), Image.Resampling.LANCZOS)
        img_array = np.array(img)
        
        if effect != 'none':
            img_array = apply_effect(img_array, effect)
        
        result = []
        
        if color_mode == 'color':
            for y in range(height):
                row = []
                for x in range(width):
                    r, g, b = img_array[y, x]
                    brightness = (0.299 * r + 0.587 * g + 0.114 * b) / 255
                    brightness = ((brightness - 0.5) * contrast + 0.5)
                    brightness = max(0, min(1, brightness))
                    char_idx = int(brightness * (len(chars) - 1))
                    char = chars[char_idx]
                    row.append({'char': char, 'color': f'rgb({r},{g},{b})'})
                result.append(row)
        
        elif color_mode in PRIDE_FLAGS or (color_mode == 'custom' and custom_colors):
            flag_colors = custom_colors if color_mode == 'custom' else PRIDE_FLAGS[color_mode]
            
            for y in range(height):
                row = []
                for x in range(width):
                    r, g, b = img_array[y, x]
                    brightness = (0.299 * r + 0.587 * g + 0.114 * b) / 255
                    brightness = ((brightness - 0.5) * contrast + 0.5)
                    brightness = max(0, min(1, brightness))
                    char_idx = int(brightness * (len(chars) - 1))
                    char = chars[char_idx]
                    color = get_stripe_color(x, y, width, height, pride_style, flag_colors)
                    row.append({'char': char, 'color': color})
                result.append(row)
        
        else:
            for y in range(height):
                row = []
                for x in range(width):
                    r, g, b = img_array[y, x]
                    brightness = (0.299 * r + 0.587 * g + 0.114 * b) / 255
                    brightness = ((brightness - 0.5) * contrast + 0.5)
                    brightness = max(0, min(1, brightness))
                    char_idx = int(brightness * (len(chars) - 1))
                    row.append({'char': chars[char_idx], 'color': None})
                result.append(row)
        
        return jsonify({'success': True, 'ascii': result})
    
    except Exception as e:
        return jsonify({'success': False, 'error': str(e)}), 500

@app.route('/health', methods=['GET'])
def health():
    return jsonify({'status': 'ok'})

if __name__ == '__main__':
    app.run(debug=True, port=5000)
