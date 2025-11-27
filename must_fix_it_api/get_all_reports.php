<?php
require 'db_connect.php';
header('Content-Type: application/json');

$response = array();
$reports_list = array();

// The base SQL query remains the same
$sql = "SELECT r.id, r.category, r.location, r.description, r.photo_url, r.status, r.timestamp, u.username 
        FROM reports AS r 
        JOIN users AS u ON r.user_id = u.id";

// --- THIS IS THE NEW LOGIC ---
// Check if a user ID to exclude has been provided
if (isset($_GET['exclude_user_id'])) {
    $exclude_id = $_GET['exclude_user_id'];
    // Add a WHERE clause to the SQL query to exclude the specified user
    $sql .= " WHERE r.user_id != ?"; // '!=' means 'not equal to'
}

// Always order by the newest first
$sql .= " ORDER BY r.timestamp DESC";

$stmt = $conn->prepare($sql);

// If we are excluding a user, we need to bind their ID to the statement
if (isset($exclude_id)) {
    $stmt->bind_param("i", $exclude_id);
}

$stmt->execute();
$result = $stmt->get_result();

if ($result) {
    if ($result->num_rows > 0) {
        while ($row = $result->fetch_assoc()) {
            $reports_list[] = $row;
        }
        $response['error'] = false;
        $response['reports'] = $reports_list;
    } else {
        $response['error'] = false;
        $response['message'] = "No other community reports found.";
        $response['reports'] = [];
    }
} else {
    $response['error'] = true;
    $response['message'] = "Error executing SQL query: " . $conn->error;
}

$stmt->close();
$conn->close();
echo json_encode($response);
?>