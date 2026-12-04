<?php
include "index.php";
$data = json_decode(file_get_contents("php://input"), true);

// Extract and sanitize input values
$user_id = $data['user_id'];
$activity_type = $data['activity_type'];
$duration = $data['duration_minutes'];
$distance = $data['distance_km'];
$sets = isset($data['sets']) ? $data['sets'] : null;
$reps = isset($data['reps']) ? $data['reps'] : null;
$weight = isset($data['weight_lifted_kg']) ? $data['weight_lifted_kg'] : null;
$calories = $data['calories_burned'];
$date_time = isset($data['date_time']) ? date("Y-m-d H:i:s", $data['date_time'] / 1000) : date("Y-m-d H:i:s");
error_log("Raw date_time: " . $data['date_time']);

$stmt = $conn->prepare("INSERT INTO activities (user_id, activity_type, duration_minutes, distance_km, sets, reps, weight_lifted_kg, calories_burned, date_time) 
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)");

$stmt->bind_param("isddiiids", $user_id, $activity_type, $duration, $distance, $sets, $reps, $weight, $calories, $date_time); // Corrected bind_param

if ($stmt->execute()) {
    echo json_encode(["success" => true]);
} else {
    echo json_encode(["success" => false, "error" => $stmt->error]);
}

$stmt->close();
$conn->close();
?>
