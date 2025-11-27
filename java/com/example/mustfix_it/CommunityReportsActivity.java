package com.example.mustfix_it;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class CommunityReportsActivity extends AppCompatActivity {

    RecyclerView recyclerViewCommunityReports;
    ReportAdapter reportAdapter;
    List<Report> reportList;
    private int loggedInUserId = -1; // Variable to hold the logged-in user's ID

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_community_reports);

        // Get the ID of the logged-in user, which was passed from the dashboard
        if (getIntent().hasExtra("LOGGED_IN_USER_ID")) {
            loggedInUserId = getIntent().getIntExtra("LOGGED_IN_USER_ID", -1);
        }

        recyclerViewCommunityReports = findViewById(R.id.recyclerViewCommunityReports);
        recyclerViewCommunityReports.setLayoutManager(new LinearLayoutManager(this));
        reportList = new ArrayList<>();
        reportAdapter = new ReportAdapter(this, reportList);
        recyclerViewCommunityReports.setAdapter(reportAdapter);

        // Now, fetch the reports
        fetchAllCommunityReports();
    }

    private void fetchAllCommunityReports() {
        // Base URL for the script
        String baseUrl = "http://192.168.189.165/must_fix_it_api/get_all_reports.php";
        String finalUrl = baseUrl;

        // If we successfully received a user ID, add it to the URL
        // This tells the PHP script to exclude this user's reports
        if (loggedInUserId != -1) {
            finalUrl = baseUrl + "?exclude_user_id=" + loggedInUserId;
        }

        StringRequest stringRequest = new StringRequest(Request.Method.GET, finalUrl,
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
                        Toast.makeText(this, "JSON Parsing Error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Toast.makeText(this, "Network Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                });

        Volley.newRequestQueue(this).add(stringRequest);
    }
}