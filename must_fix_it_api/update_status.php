<?php
require 'db_connect.php';
header('Content-Type: application/json');

$response = array();

// Check if the request is POST and the required parameters are sent
if ($_SERVER['REQUEST_METHOD'] == 'POST' && isset($_POST['report_id']) && isset($_POST['status'])) {
    
    $report_id = $_POST['report_id'];
    $new_status = $_POST['status'];

    // A list of allowed statuses to prevent invalid data
    $allowed_statuses = ['New', 'In Progress', 'Resolved'];

    if (in_array($new_status, $allowed_statuses)) {
        // Prepare the UPDATE statement
        $stmt = $conn->prepare("UPDATE reports SET status = ? WHERE id = ?");
        $stmt->bind_param("si", $new_status, $report_id);

        // Execute the statement and check if it was successful
        if ($stmt->execute()) {
            // Check if any row was actually updated
            if ($stmt->affected_rows > 0) {
                $response['error'] = false;
                $response['message'] = "Status updated successfully.";
            } else {
                $response['error'] = true;
                $response['message'] = "No report found with that ID, or status is already set.";
            }
        } else {
            $response['error'] = true;
            $response['message'] = "Failed to update status: " . $stmt->error;
        }
        $stmt->close();
    } else {
        $response['error'] = true;
        $response['message'] = "Invalid status value provided.";
    }
} else {
    $response['error'] = true;
    $response['message'] = "Invalid request or missing parameters.";
}

$conn->close();
echo json_encode($response);
?>