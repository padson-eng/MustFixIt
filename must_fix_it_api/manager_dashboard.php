<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Manager Dashboard - MUST Fix-It</title>
    <style>
        body { font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif; background-color: #f8f9fa; margin: 0; padding: 20px; }
        h1 { text-align: center; color: #343a40; }
        table { width: 100%; border-collapse: collapse; margin-top: 20px; background-color: #fff; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }
        th, td { border: 1px solid #dee2e6; padding: 12px; text-align: left; vertical-align: middle; }
        th { background-color: #0056b3; color: white; }
        tr:nth-child(even) { background-color: #f2f2f2; }
        img { max-width: 150px; max-height: 150px; border-radius: 4px; cursor: pointer; }
        select, button { padding: 8px; border-radius: 4px; border: 1px solid #ccc; }
        button { background-color: #28a745; color: white; cursor: pointer; border: none; }
        button:hover { background-color: #218838; }
        .status-New { color: #007bff; font-weight: bold; }
        .status-In-Progress { color: #ffc107; font-weight: bold; }
        .status-Resolved { color: #28a745; font-weight: bold; }
        #message-container { text-align: center; padding: 10px; margin-top: 15px; border-radius: 5px; display: none; font-weight: bold; }
        .success { background-color: #d4edda; color: #155724; }
        .error { background-color: #f8d7da; color: #721c24; }
    </style>
</head>
<body>

    <h1>Maintenance Reports Dashboard</h1>
    <div id="message-container"></div>
    <table>
        <thead>
            <tr>
                <th>ID</th>
                <th>Submitted By</th>
                <th>Category</th>
                <th>Location</th>
                <th>Description</th>
                <th>Photo</th>
                <th>Submitted At</th>
                <th>Status</th>
                <th>Action</th>
            </tr>
        </thead>
        <tbody id="reports-table-body">
            <!-- Data will be loaded here -->
        < /tbody>
    </table>

    <script>
        // URLs for our API endpoints. Using full paths is more reliable.
        const GET_REPORTS_URL = 'http://192.168.2.167/must_fix_it_api/get_all_reports.php';
        const UPDATE_STATUS_URL = 'http://192.168.2.167/must_fix_it_api/update_status.php';

        // This function runs as soon as the page is loaded
        document.addEventListener('DOMContentLoaded', function() {
            fetchAllReports();
        });

        function fetchAllReports() {
            fetch(GET_REPORTS_URL)
                .then(response => {
                    if (!response.ok) {
                        throw new Error('Network response was not ok: ' + response.statusText);
                    }
                    return response.json();
                })
                .then(data => {
                    const tableBody = document.getElementById('reports-table-body');
                    tableBody.innerHTML = ''; // Clear existing rows

                    if (data.error || !data.reports || data.reports.length === 0) {
                        const message = data.message || 'No reports to display.';
                        tableBody.innerHTML = `<tr><td colspan="9" style="text-align:center;">${message}</td></tr>`;
                        return;
                    }

                    data.reports.forEach(report => {
                        const row = tableBody.insertRow();
                        const statusClass = `status-${report.status.replace(' ', '-')}`;
                        
                        row.innerHTML = `
                            <td>${report.id}</td>
                            <td>${report.username}</td>
                            <td>${report.category}</td>
                            <td>${report.location}</td>
                            <td>${report.description}</td>
                            <td><a href="${report.photo_url}" target="_blank"><img src="${report.photo_url}" alt="Report Photo"></a></td>
                            <td>${report.timestamp}</td>
                            <td><span class="${statusClass}">${report.status}</span></td>
                            <td>
                                <select>
                                    <option value="New" ${report.status === 'New' ? 'selected' : ''}>New</option>
                                    <option value="In Progress" ${report.status === 'In Progress' ? 'selected' : ''}>In Progress</option>
                                    <option value="Resolved" ${report.status === 'Resolved' ? 'selected' : ''}>Resolved</option>
                                </select>
                                <button onclick="updateStatus(${report.id}, this)">Save</button>
                            </td>
                        `;
                    });
                })
                .catch(error => {
                    console.error('Fetch Error:', error); // Log the detailed error to the console
                    document.getElementById('reports-table-body').innerHTML = `<tr><td colspan="9" style="text-align:center; color: red;"><b>Error:</b> Could not load reports. Check console for details.</td></tr>`;
                });
        }

        function updateStatus(reportId, buttonElement) {
            const selectElement = buttonElement.previousElementSibling;
            const newStatus = selectElement.value;

            const formData = new FormData();
            formData.append('report_id', reportId);
            formData.append('status', newStatus);

            fetch(UPDATE_STATUS_URL, {
                method: 'POST',
                body: formData
            })
            .then(response => response.json())
            .then(data => {
                displayMessage(data.message, data.error);
                if (!data.error) {
                    fetchAllReports(); // Refresh the table on success
                }
            })
            .catch(error => {
                console.error('Update Error:', error);
                displayMessage('Update failed due to a network error.', true);
            });
        }

        function displayMessage(message, isError) {
            const messageContainer = document.getElementById('message-container');
            messageContainer.textContent = message;
            messageContainer.className = isError ? 'error' : 'success';
            messageContainer.style.display = 'block';
            setTimeout(() => { messageContainer.style.display = 'none'; }, 3000);
        }
    </script>

</body>
</html>