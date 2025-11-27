<?php
require 'db_connect.php';
header('Content-Type: application/json');
$response = array();

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    if (isset($_POST['username']) && isset($_POST['password'])) {
        $username = $_POST['username'];
        $password = $_POST['password'];

        $stmt = $conn->prepare("SELECT id, password FROM users WHERE username = ?");
        $stmt->bind_param("s", $username);
        $stmt->execute();
        $stmt->store_result();

        if ($stmt->num_rows > 0) {
            $stmt->bind_result($user_id, $hashed_password);
            $stmt->fetch();

            if (password_verify($password, $hashed_password)) {
                // Password is correct
                $response['error'] = false;
                $response['message'] = "Login successful.";
                $response['user_id'] = $user_id;
                $response['username'] = $username; // THIS IS THE NEW LINE WE ADDED
            } else {
                $response['error'] = true;
                $response['message'] = "Invalid username or password.";
            }
        } else {
            $response['error'] = true;
            $response['message'] = "Invalid username or password.";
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