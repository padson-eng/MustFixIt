<?php
require 'db_connect.php';
header('Content-Type: application/json');
$response = array();

// The target directory for uploaded images
$target_dir = "uploads/";

// Check if the request is a POST request and if the required fields are set
if ($_SERVER['REQUEST_METHOD'] == 'POST' && isset($_POST['user_id']) && isset($_FILES['photo'])) {
    
    $user_id = $_POST['user_id'];
    $category = isset($_POST['category']) ? $_POST['category'] : 'Other';
    $location = isset($_POST['location']) ? $_POST['location'] : '';
    $description = isset($_POST['description']) ? $_POST['description'] : '';

    // --- Handle File Upload ---
    $photo_file = $_FILES['photo'];
    $file_name = basename($photo_file["name"]);
    $file_extension = strtolower(pathinfo($file_name, PATHINFO_EXTENSION));
    
    // Create a unique file name to prevent overwriting
    $unique_file_name = uniqid() . '.' . $file_extension;
    $target_path = $target_dir . $unique_file_name;
    
    // The URL that will be stored in the database
    // This creates a full URL like http://10.0.2.2/must_fix_it_api/uploads/xxxxx.jpg
    $photo_url = "http://" . $_SERVER['HTTP_HOST'] . "/must_fix_it_api/" . $target_path;

    // Check if the file is a valid image
    $check = getimagesize($photo_file["tmp_name"]);
    if($check === false) {
        $response['error'] = true;
        $response['message'] = "File is not a valid image.";
        echo json_encode($response);
        exit();
    }

    // Try to move the uploaded file to the target directory
    if (move_uploaded_file($photo_file["tmp_name"], $target_path)) {
        // File uploaded successfully, now insert into database
        $stmt = $conn->prepare("INSERT INTO reports (user_id, category, location, description, photo_url) VALUES (?, ?, ?, ?, ?)");
        $stmt->bind_param("issss", $user_id, $category, $location, $description, $photo_url);
        
        if ($stmt->execute()) {
            $response['error'] = false;
            $response['message'] = "Report submitted successfully!";
        } else {
            $response['error'] = true;
            $response['message'] = "Database insertion failed: " . $stmt->error;
        }
        $stmt->close();
    } else {
        $response['error'] = true;
        $response['message'] = "Sorry, there was an error uploading your file.";
    }

} else {
    $response['error'] = true;
    $response['message'] = "Invalid request or missing required parameters.";
}

$conn->close();
echo json_encode($response);
?>