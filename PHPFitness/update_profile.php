<?php
 include "index.php";
 function updateProfile($conn) {
    // Get POST values safely
    $email  = $_POST['email'] ?? '';
    $age    = $_POST['age'] ?? null;
    $height = $_POST['height'] ?? null;
    $weight = $_POST['weight'] ?? null;

    // Validate input
    if ($email === null || $age === null || $height === null || $weight === null) {
        echo json_encode([
            "status" => "error",
            "message" => "All fields (email, age, height, weight) are required."
        ]);
        return;
    }

    // Sanitize and prepare the SQL
    $email  = mysqli_real_escape_string($conn, $email);
    $age    = (int)$age;
    $height = (float)$height;
    $weight = (float)$weight;

    $sql = "UPDATE users 
            SET age = $age, height_cm = $height, weight_kg = $weight 
            WHERE email = '$email'";

    // Run query and respond
    if (mysqli_query($conn, $sql)) {
        echo "true";
    } else {
        echo json_encode([
            "status" => "error",
            "message" => "Update failed: " . mysqli_error($conn)
        ]);
    }
}

// Call function only for POST request
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    updateProfile($conn);
}

// Close the connection
$conn->close();
?>
