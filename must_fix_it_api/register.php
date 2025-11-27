<?php
require 'db_connect.php';
header('Content-Type: application/json');
$response = array();
if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    if (isset($_POST['username']) && isset($_POST['password'])) {
        $username = $_POST['username'];
        $password = $_POST['password'];
        $stmt = $conn->prepare("SELECT id FROM users WHERE username = ?");
        $stmt->bind_param("s", $username);
        $stmt->execute();
        $stmt->store_result();
        if ($stmt->num_rows > 0) {
            $response['error'] = true;
            $response['message'] = "Username already exists.";
        } else {
            $hashed_password = password_hash($password, PASSWORD_DEFAULT);
            $stmt = $conn->prepare("INSERT INTO users (username, password) VALUES (?, ?)");
            $stmt->bind_param("ss", $username, $hashed_password);
            if ($stmt->execute()) {
                $response['error'] = false;
                $response['message'] = "User registered successfully.";
            } else {
                $response['error'] = true;
                $response['message'] = "Registration failed.";
            }
        }
        $stmt->close();
    } else {
        $response['error'] = true;
        $response['message'] = "Required fields are missing.";
    }
} else {
    $response['error'] = true;
    $response['message'] = "Invalid request method.";
}
$conn->close();
echo json_encode($response);
?>