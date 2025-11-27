package com.example.mustfix_it;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class StudentDashboardActivity extends AppCompatActivity {

    TextView textViewWelcome;
    Button buttonSubmitReport, buttonViewCommunityReports;
    RecyclerView recyclerViewReports;
    ReportAdapter reportAdapter;
    List<Report> reportList;
    private int userId;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        textViewWelcome = findViewById(R.id.textViewWelcome);
        buttonSubmitReport = findViewById(R.id.buttonSubmitReport);
        buttonViewCommunityReports = findViewById(R.id.buttonViewCommunityReports);
        recyclerViewReports = findViewById(R.id.recyclerViewReports);

        recyclerViewReports.setLayoutManager(new LinearLayoutManager(this));
        reportList = new ArrayList<>();
        reportAdapter = new ReportAdapter(this, reportList);
        recyclerViewReports.setAdapter(reportAdapter);

        if (getIntent().hasExtra("USER_ID") && getIntent().hasExtra("USERNAME")) {
            userId = getIntent().getIntExtra("USER_ID", -1);
            String fullUsername = getIntent().getStringExtra("USERNAME");
            String firstName = fullUsername.split(" ")[0];
            textViewWelcome.setText("Welcome, " + firstName + "!");
            fetchMyReports();
        } else {
            Toast.makeText(this, "Error: User data missing.", Toast.LENGTH_LONG).show();
        }

        buttonSubmitReport.setOnClickListener(v -> {
            Intent intent = new Intent(StudentDashboardActivity.this, SubmitReportActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        // THIS IS THE CORRECTED AND FINAL ONCLICK LISTENER
        buttonViewCommunityReports.setOnClickListener(v -> {
            Intent intent = new Intent(StudentDashboardActivity.this, CommunityReportsActivity.class);
            // This line now correctly passes the logged-in user's ID
            intent.putExtra("LOGGED_IN_USER_ID", userId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (userId != -1) {
            fetchMyReports();
        }
    }

    private void fetchMyReports() {
        // Ensure you are using your correct IP Address here
        String url = "http://192.168.189.165/must_fix_it_api/get_my_reports.php?user_id=" + userId;
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        if (!jsonObject.getBoolean("error")) {
                            JSONArray reportsArray = jsonObject.getJSONArray("reports");
                            reportList.clear();
                            for (int i = 0; i < reportsArray.length(); i++) {
                                JSONObject reportObject = reportsArray.getJSONObject(i);
                                Report report = new Report(
                                        reportObject.getInt("id"),
                                        reportObject.getString("category"),
                                        reportObject.getString("location"),
                                        reportObject.getString("description"),
                                        reportObject.getString("photo_url"),
                                        reportObject.getString("status"),
                                        reportObject.getString("timestamp"),
                                        reportObject.getString("username")
                                );
                                reportList.add(report);
                            }
                            reportAdapter.notifyDataSetChanged();
                        } else {
                            Toast.makeText(this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "JSON Parsing Error while fetching my reports.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Toast.makeText(this, "Network Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                });
        Volley.newRequestQueue(this).add(stringRequest);
    }
}