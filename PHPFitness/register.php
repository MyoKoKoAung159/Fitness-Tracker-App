<?php
include "index.php";
function registerUser($conn)
{
    $username = $_POST['username'] ?? '';
    $email = $_POST['email'] ?? '';
    $password = $_POST['password'] ?? '';

    if (empty($username) || empty($email) || empty($password)) {
        echo json_encode(["status" => "error", "message" => "All fields are required."]);
        return;
    }

    // Securely hash password
    $hashedPassword = password_hash($password, PASSWORD_DEFAULT);

    // Check if user/email exists
    $checkSql = "SELECT * FROM users WHERE email = '$email' OR username = '$username'";
    $result = mysqli_query($conn, $checkSql);

    if (mysqli_num_rows($result) > 0) {
        echo json_encode(["status" => "error", "message" => "Username or email already exists."]);
        return;
    }

    // Insert new user (no age, weight, height yet)
    $insertSql = "INSERT INTO users (username, email, password) 
                  VALUES ('$username', '$email', '$hashedPassword')";

    if (mysqli_query($conn, $insertSql)) {
        $userId = mysqli_insert_id($conn); 

        // Return success response with user data
        echo json_encode([
            "status" => "success",
            "user" => [
                "id" => $userId,
                "username" => $username,
                "email" => $email
            ]
        ]);
    } else {
        echo json_encode(["status" => "error", "message" => "Registration failed."]);
    }
}

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    registerUser($conn);
}

$conn->close();
