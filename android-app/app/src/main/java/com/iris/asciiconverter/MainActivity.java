package com.iris.asciiconverter;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int PERMISSION_REQUEST_CODE = 100;

    private ImageView imagePreview;
    private TextView asciiOutput;
    private Button selectImageBtn, convertBtn, copyBtn, downloadBtn;
    private SeekBar widthSeekBar, contrastSeekBar;
    private TextView widthValue, contrastValue;
    private Spinner charSetSpinner, colorModeSpinner;
    private EditText customPaletteInput;
    private Button applyPaletteBtn;

    private Bitmap selectedBitmap;
    private Map<String, String> charSets;
    private String customPalette = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeCharSets();
        initializeViews();
        setupListeners();
        requestPermissions();
    }

    private void initializeCharSets() {
        charSets = new HashMap<>();
        charSets.put("Standard", " .:-=+*#%@");
        charSets.put("Detailed", " .\':;,^-~\"+<>i!lI?/\\|()1{}[]rcvunxzjftLCJUYXZO0Qoahkbdpqwm*WMB8&%$#@");
        charSets.put("Simple", " .,;+#@");
        charSets.put("Blocks", " ░▒▓█");
        charSets.put("Unicode", " ⌊⌋⌉⌈‱⁝‼⌂⁒⁊⏕$฿₩₢௹৲₵ϐὥὟἿ⩲⩯⩨⩥⩞⩣⩄⨷⨨⨝⨕⨅⨈⨉⨆⋱⋳⋰⋮⋯⋟⋜⋛⋘⊳⊴⊠⊬⊮⊫∵∰∯ↂↈ∑∎∏∐ⅻⅸⅴⅫⁱ⁵⅔⅚■◻□◪◩◘⌌⌜◭◬◿◺◴◷◳◨◢◣◤◥◝◟◞◗◒▽▼◈◌●▴◄►◅▷▰⇿▤▪▫▯▮▦▣▥▨▬▭⇻⇺⇶⇯⇬⇫⇮⇱⇵⇷⇸⇼⇪");
        charSets.put("Custom", "");
    }

    private void initializeViews() {
        imagePreview = findViewById(R.id.imagePreview);
        asciiOutput = findViewById(R.id.asciiOutput);
        selectImageBtn = findViewById(R.id.selectImageBtn);
        convertBtn = findViewById(R.id.convertBtn);
        copyBtn = findViewById(R.id.copyBtn);
        downloadBtn = findViewById(R.id.downloadBtn);
        widthSeekBar = findViewById(R.id.widthSeekBar);
        contrastSeekBar = findViewById(R.id.contrastSeekBar);
        widthValue = findViewById(R.id.widthValue);
        contrastValue = findViewById(R.id.contrastValue);
        charSetSpinner = findViewById(R.id.charSetSpinner);
        colorModeSpinner = findViewById(R.id.colorModeSpinner);
        customPaletteInput = findViewById(R.id.customPaletteInput);
        applyPaletteBtn = findViewById(R.id.applyPaletteBtn);

        // Setup spinners
        ArrayAdapter<CharSequence> charSetAdapter = ArrayAdapter.createFromResource(this,
                R.array.char_sets, android.R.layout.simple_spinner_item);
        charSetAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        charSetSpinner.setAdapter(charSetAdapter);

        ArrayAdapter<CharSequence> colorModeAdapter = ArrayAdapter.createFromResource(this,
                R.array.color_modes, android.R.layout.simple_spinner_item);
        colorModeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        colorModeSpinner.setAdapter(colorModeAdapter);
    }

    private void setupListeners() {
        selectImageBtn.setOnClickListener(v -> openImagePicker());
        convertBtn.setOnClickListener(v -> convertToASCII());
        copyBtn.setOnClickListener(v -> copyToClipboard());
        downloadBtn.setOnClickListener(v -> downloadASCII());
        applyPaletteBtn.setOnClickListener(v -> applyCustomPalette());

        widthSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                widthValue.setText(String.valueOf(progress));
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        contrastSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                contrastValue.setText(progress + "%");
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void requestPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    PERMISSION_REQUEST_CODE);
        }
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            try {
                InputStream inputStream = getContentResolver().openInputStream(imageUri);
                selectedBitmap = BitmapFactory.decodeStream(inputStream);
                imagePreview.setImageBitmap(selectedBitmap);
                imagePreview.setVisibility(View.VISIBLE);
            } catch (Exception e) {
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void applyCustomPalette() {
        String input = customPaletteInput.getText().toString();
        if (input.trim().isEmpty()) {
            Toast.makeText(this, "Please enter a custom palette", Toast.LENGTH_SHORT).show();
            return;
        }
        customPalette = input;
        charSetSpinner.setSelection(5); // Custom option
        Toast.makeText(this, "Custom palette applied", Toast.LENGTH_SHORT).show();
    }

    private void convertToASCII() {
        if (selectedBitmap == null) {
            Toast.makeText(this, "Please select an image first", Toast.LENGTH_SHORT).show();
            return;
        }

        int width = widthSeekBar.getProgress();
        float contrast = contrastSeekBar.getProgress() / 100f;
        String selectedCharSet = charSetSpinner.getSelectedItem().toString();
        String chars = charSets.get(selectedCharSet);
        
        if (selectedCharSet.equals("Custom")) {
            chars = customPalette.isEmpty() ? charSets.get("Standard") : customPalette;
        }

        int aspectRatio = selectedBitmap.getHeight() / selectedBitmap.getWidth();
        int height = (int) (width * aspectRatio * 0.5);

        Bitmap scaledBitmap = Bitmap.createScaledBitmap(selectedBitmap, width, height, true);
        StringBuilder asciiArt = new StringBuilder();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = scaledBitmap.getPixel(x, y);
                int r = Color.red(pixel);
                int g = Color.green(pixel);
                int b = Color.blue(pixel);
                
                // Apply contrast
                r = (int) Math.min(255, Math.max(0, (r - 128) * contrast + 128));
                g = (int) Math.min(255, Math.max(0, (g - 128) * contrast + 128));
                b = (int) Math.min(255, Math.max(0, (b - 128) * contrast + 128));
                
                int brightness = (r + g + b) / 3;
                int charIndex = (int) ((brightness / 255.0) * (chars.length() - 1));
                asciiArt.append(chars.charAt(charIndex));
            }
            asciiArt.append("\n");
        }

        asciiOutput.setText(asciiArt.toString());
        asciiOutput.setVisibility(View.VISIBLE);
    }

    private void copyToClipboard() {
        String text = asciiOutput.getText().toString();
        if (text.isEmpty()) {
            Toast.makeText(this, "No ASCII art to copy", Toast.LENGTH_SHORT).show();
            return;
        }
        
        android.content.ClipboardManager clipboard = 
            (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        android.content.ClipData clip = android.content.ClipData.newPlainText("ASCII Art", text);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied to clipboard!", Toast.LENGTH_SHORT).show();
    }

    private void downloadASCII() {
        String text = asciiOutput.getText().toString();
        if (text.isEmpty()) {
            Toast.makeText(this, "No ASCII art to download", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            File file = new File(downloadsDir, "ascii-art-" + System.currentTimeMillis() + ".txt");
            
            FileOutputStream fos = new FileOutputStream(file);
            fos.write(text.getBytes());
            fos.close();
            
            Toast.makeText(this, "Saved to Downloads: " + file.getName(), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Failed to save file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
