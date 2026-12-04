package com.example.assignment_1;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.assignment_1.databinding.ActivityEditCardBinding;
import com.example.assignment_1.db.AppDatabase;
import com.example.assignment_1.db.Recipe;

public class EditCard extends AppCompatActivity {

    private ActivityEditCardBinding binding;
    private Recipe currentRecipe;
    private String selectedImageUriStr = "";
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityEditCardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        currentRecipe = (Recipe) getIntent().getSerializableExtra("recipe");

        if (currentRecipe == null) {
            Toast.makeText(this, "Error loading recipe data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.etMealName.setText(currentRecipe.getName());
        binding.etPrice.setText(currentRecipe.getPrice());
        binding.etDescription.setText(currentRecipe.getDescription());
        binding.etPrepTime.setText(currentRecipe.getPrepTime());

        selectedImageUriStr = currentRecipe.getImageUri() != null ? currentRecipe.getImageUri() : "";
        if (!selectedImageUriStr.isEmpty()) {
            loadAndBlurImage(Uri.parse(selectedImageUriStr));
        }

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        if (uri != null) {
                            try {
                                getContentResolver().takePersistableUriPermission(
                                        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                                );
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            selectedImageUriStr = uri.toString();
                            loadAndBlurImage(uri);
                        }
                    }
                }
        );

        binding.btnSelectImage.setOnClickListener(v -> openImagePicker());
        binding.btnSave.setOnClickListener(v -> updateRecipe());
        binding.btnCancel.setOnClickListener(v -> finish());
    }

    private void loadAndBlurImage(Uri uri) {
        if (uri == null) return;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                binding.ivMealImage.setImageURI(uri);
                binding.ivMealImage.setRenderEffect(RenderEffect.createBlurEffect(12f, 12f, Shader.TileMode.CLAMP));
            } else {
                Bitmap blurred = getBlurredBitmapFromUri(uri, 8);
                if (blurred != null) {
                    binding.ivMealImage.setImageBitmap(blurred);
                } else {
                    binding.ivMealImage.setImageURI(uri);
                }
            }
        } catch (Exception e) {
            binding.ivMealImage.setImageResource(R.drawable.ic_launcher_background);
        }
    }

    private Bitmap getBlurredBitmapFromUri(Uri uri, float radius) {
        try {
            Bitmap original = MediaStore.Images.Media.getBitmap(this.getContentResolver(), uri);
            if (original == null) return null;
            int width = Math.max(1, Math.round(original.getWidth() * 0.3f));
            int height = Math.max(1, Math.round(original.getHeight() * 0.3f));
            Bitmap scaled = Bitmap.createScaledBitmap(original, width, height, true);
            return fastBlur(scaled, (int) radius);
        } catch (Exception e) {
            return null;
        }
    }

    private Bitmap fastBlur(Bitmap sentBitmap, int radius) {
        Bitmap bitmap = sentBitmap.copy(sentBitmap.getConfig(), true);
        if (radius < 1) return null;

        int w = bitmap.getWidth();
        int h = bitmap.getHeight();
        int[] pix = new int[w * h];
        bitmap.getPixels(pix, 0, w, 0, 0, w, h);

        int wm = w - 1;
        int hm = h - 1;
        int wh = w * h;
        int div = radius + radius + 1;

        int r[] = new int[wh];
        int g[] = new int[wh];
        int b[] = new int[wh];
        int rsum, gsum, bsum, x, y, i, p, yp, yi, yw;
        int vmin[] = new int[Math.max(w, h)];

        int divsum = (div + 1) >> 1;
        divsum *= divsum;
        int dv[] = new int[256 * divsum];
        for (i = 0; i < 256 * divsum; i++) {
            dv[i] = (i / divsum);
        }

        yw = yi = 0;
        int[][] stack = new int[div][3];
        int stackpointer;
        int stackstart;
        int[] sir;
        int r1 = radius + 1;
        int routsum, goutsum, boutsum;
        int rinsum, ginsum, binsum;

        for (y = 0; y < h; y++) {
            rinsum = ginsum = binsum = routsum = goutsum = boutsum = rsum = gsum = bsum = 0;
            for (i = -radius; i <= radius; i++) {
                p = pix[yi + Math.min(wm, Math.max(i, 0))];
                sir = stack[i + radius];
                sir[0] = (p & 0xff0000) >> 16;
                sir[1] = (p & 0x00ff00) >> 8;
                sir[2] = (p & 0x0000ff);
                rsum += sir[0] * (r1 - Math.abs(i));
                gsum += sir[1] * (r1 - Math.abs(i));
                bsum += sir[2] * (r1 - Math.abs(i));
                if (i > 0) {
                    rinsum += sir[0];
                    ginsum += sir[1];
                    binsum += sir[2];
                } else {
                    routsum += sir[0];
                    goutsum += sir[1];
                    boutsum += sir[2];
                }
            }
            stackpointer = radius;

            for (x = 0; x < w; x++) {
                r[yi] = dv[rsum];
                g[yi] = dv[gsum];
                b[yi] = dv[bsum];

                rsum -= routsum;
                gsum -= goutsum;
                bsum -= boutsum;

                stackstart = stackpointer - radius + div;
                sir = stack[stackstart % div];

                routsum -= sir[0];
                goutsum -= sir[1];
                boutsum -= sir[2];

                if (y == 0) {
                    vmin[x] = Math.min(x + radius + 1, wm);
                }
                p = pix[yw + vmin[x]];

                sir[0] = (p & 0xff0000) >> 16;
                sir[1] = (p & 0x00ff00) >> 8;
                sir[2] = (p & 0x0000ff);

                rinsum += sir[0];
                ginsum += sir[1];
                binsum += sir[2];

                rsum += rinsum;
                gsum += ginsum;
                bsum += binsum;

                stackpointer = (stackpointer + 1) % div;
                sir = stack[(stackpointer) % div];

                routsum += sir[0];
                goutsum -= sir[1];
                boutsum -= sir[2];

                rinsum -= sir[0];
                ginsum -= sir[1];
                binsum -= sir[2];

                yi++;
            }
            yw += w;
        }
        for (x = 0; x < w; x++) {
            rinsum = ginsum = binsum = routsum = goutsum = boutsum = rsum = gsum = bsum = 0;
            yp = -radius * w;
            for (i = -radius; i <= radius; i++) {
                yi = Math.max(0, yp) + x;
                sir = stack[i + radius];
                sir[0] = r[yi];
                sir[1] = g[yi];
                sir[2] = b[yi];
                rsum += r[yi] * (r1 - Math.abs(i));
                gsum += g[yi] * (r1 - Math.abs(i));
                bsum += b[yi] * (r1 - Math.abs(i));
                if (i > 0) {
                    rinsum += sir[0];
                    ginsum += sir[1];
                    binsum += sir[2];
                } else {
                    routsum += sir[0];
                    goutsum += sir[1];
                    boutsum += sir[2];
                }
                if (i < hm) {
                    yp += w;
                }
            }
            yi = x;
            stackpointer = radius;
            for (y = 0; y < h; y++) {
                pix[yi] = (0xff000000 & pix[yi]) | (dv[rsum] << 16) | (dv[gsum] << 8) | dv[bsum];

                rsum -= routsum;
                gsum -= goutsum;
                bsum -= boutsum;

                stackstart = stackpointer - radius + div;
                sir = stack[stackstart % div];

                routsum -= sir[0];
                goutsum -= sir[1];
                boutsum -= sir[2];

                if (x == 0) {
                    vmin[y] = Math.min(y + r1, hm) * w;
                }
                p = x + vmin[y];

                sir[0] = r[p];
                sir[1] = g[p];
                sir[2] = b[p];

                rinsum += sir[0];
                ginsum += sir[1];
                binsum += sir[2];

                rsum += rinsum;
                gsum += ginsum;
                bsum += binsum;

                stackpointer = (stackpointer + 1) % div;
                sir = stack[stackpointer];

                routsum += sir[0];
                goutsum += sir[1];
                boutsum += sir[2];

                rinsum -= sir[0];
                ginsum -= sir[1];
                binsum -= sir[2];

                yi += w;
            }
        }
        bitmap.setPixels(pix, 0, w, 0, 0, w, h);
        return bitmap;
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        imagePickerLauncher.launch(intent);
    }

    private void updateRecipe() {
        String name = binding.etMealName.getText() != null ? binding.etMealName.getText().toString().trim() : "";
        String price = binding.etPrice.getText() != null ? binding.etPrice.getText().toString().trim() : "";
        String description = binding.etDescription.getText() != null ? binding.etDescription.getText().toString().trim() : "";
        String prepTime = binding.etPrepTime.getText() != null ? binding.etPrepTime.getText().toString().trim() : "";

        if (selectedImageUriStr.isEmpty()) {
            Toast.makeText(this, "Please select a meal image", Toast.LENGTH_SHORT).show();
            return;
        }

        if (name.isEmpty() || price.isEmpty() || description.isEmpty() || prepTime.isEmpty()) {
            Toast.makeText(this, "All fields are required. Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        currentRecipe.setName(name);
        currentRecipe.setPrice(price);
        currentRecipe.setDescription(description);
        currentRecipe.setPrepTime(prepTime);
        currentRecipe.setImageUri(selectedImageUriStr);

        AppDatabase.getInstance(this).recipeDao().update(currentRecipe);

        Toast.makeText(this, "Recipe Updated Successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }
}