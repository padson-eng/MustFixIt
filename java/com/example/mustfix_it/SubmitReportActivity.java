package com.example.mustfix_it;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.Volley;
import com.squareup.picasso.Picasso;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class SubmitReportActivity extends AppCompatActivity {

    // UI elements
    ImageView imageViewPhoto;
    Spinner spinnerCategory;
    EditText editTextLocation, editTextDescription;
    Button buttonSubmit;

    private int userId;
    private Uri selectedImageUri;

    // !!! IMPORTANT: REPLACE "YOUR_IP_ADDRESS" WITH YOUR ACTUAL COMPUTER'S IP ADDRESS !!!
    private static final String SUBMIT_URL = "http://192.168.189.165/must_fix_it_api/submit_report.php";

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    Picasso.get().load(selectedImageUri).into(imageViewPhoto);
                } else {
                    Toast.makeText(this, "No image selected", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_submit_report);

        imageViewPhoto = findViewById(R.id.imageViewPhoto);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        editTextLocation = findViewById(R.id.editTextLocation);
        editTextDescription = findViewById(R.id.editTextDescription);
        buttonSubmit = findViewById(R.id.buttonSubmit);

        if (getIntent().hasExtra("USER_ID")) {
            userId = getIntent().getIntExtra("USER_ID", -1);
        } else {
            Toast.makeText(this, "Error: User ID not found.", Toast.LENGTH_LONG).show();
            buttonSubmit.setEnabled(false);
        }

        imageViewPhoto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });

        // --- THIS IS THE FINAL LOGIC FOR THE SUBMIT BUTTON ---
        buttonSubmit.setOnClickListener(v -> {
            submitReport();
        });
    }

    private void submitReport() {
        // Get all the data from the UI fields
        final String category = spinnerCategory.getSelectedItem().toString();
        final String location = editTextLocation.getText().toString().trim();
        final String description = editTextDescription.getText().toString().trim();

        // --- VALIDATION ---
        if (location.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Location and Description cannot be empty.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedImageUri == null) {
            Toast.makeText(this, "Please select an image.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (userId == -1) {
            Toast.makeText(this, "Cannot submit without a valid User ID.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show a loading dialog
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Submitting Report...");
        progressDialog.show();

        // Create the multipart request
        VolleyMultipartRequest multipartRequest = new VolleyMultipartRequest(Request.Method.POST, SUBMIT_URL,
                new Response.Listener<NetworkResponse>() {
                    @Override
                    public void onResponse(NetworkResponse response) {
                        progressDialog.dismiss();
                        try {
                            String jsonStr = new String(response.data);
                            JSONObject jsonObject = new JSONObject(jsonStr);
                            boolean error = jsonObject.getBoolean("error");
                            String message = jsonObject.getString("message");

                            Toast.makeText(SubmitReportActivity.this, message, Toast.LENGTH_LONG).show();
                            if (!error) {
                                // If submission is successful, close this activity and go back to the dashboard
                                finish();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(SubmitReportActivity.this, "JSON parsing error!", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        progressDialog.dismiss();
                        Toast.makeText(SubmitReportActivity.this, "Network Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                // These are the text parameters
                Map<String, String> params = new HashMap<>();
                params.put("user_id", String.valueOf(userId));
                params.put("category", category);
                params.put("location", location);
                params.put("description", description);
                return params;
            }

            @Override
            protected Map<String, DataPart> getByteData() {
                // This is the file parameter
                Map<String, DataPart> params = new HashMap<>();
                try {
                    // We convert the image URI to a byte array
                    Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImageUri);
                    ByteArrayOutputStream stream = new ByteArrayOutputStream();
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 80, stream);
                    byte[] imageData = stream.toByteArray();
                    // The key "photo" must match the key in the PHP script ($_FILES['photo'])
                    params.put("photo", new DataPart("report_image.jpg", imageData));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                return params;
            }
        };

        // Add the request to the Volley request queue
        Volley.newRequestQueue(this).add(multipartRequest);
    }
}