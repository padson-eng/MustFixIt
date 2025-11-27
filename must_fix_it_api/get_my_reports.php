<?php
require 'db_connect.php';
header('Content-Type: application/json');
$response = array();

if (isset($_GET['user_id'])) {
    $user_id = $_GET['user_id'];

    // UPDATED QUERY: We are now joining with the users table to get the username
    $stmt = $conn->prepare("SELECT r.id, r.category, r.location, r.description, r.photo_url, r.status, r.timestamp, u.username 
                            FROM reports AS r 
                            JOIN users AS u ON r.user_id = u.id
                            WHERE r.user_id = ? 
                            ORDER BY r.timestamp DESC");
    $stmt->bind_param("i", $user_id);
    $stmt->execute();
    $result = $stmt->get_result();

    $reports = array();
    while ($row = $result->fetch_assoc()) {
        $reports[] = $row;
    }

    $response['error'] = false;
    $response['reports'] = $reports;
    
    $stmt->close();
} else {
    $response['error'] = true;
    $response['message'] = "Required user_id is missing.";
}

$conn->close();
echo json_encode($response);
?>