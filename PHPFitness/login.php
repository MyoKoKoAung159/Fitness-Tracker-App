<?php
include "index.php";

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $email = $_POST['email'] ?? '';
    $password = $_POST['password'] ?? '';

    if (empty($email) || empty($password)) {
        echo json_encode(["success" => false, "message" => "All fields are required"]);
        return;
    }

    // Updated the column name here to match the correct one
    $sql = "SELECT id, username, email, password, login_failed_attempts, is_locked FROM users WHERE email = ?";
    $stmt = $conn->prepare($sql);
    $stmt->bind_param("s", $email);
    $stmt->execute();
    $result = $stmt->get_result();

    if ($row = $result->fetch_assoc()) {
        $hashedPassword = $row['password'];
        $failAttempts = (int)$row['login_failed_attempts']; // Corrected column name
        $isLocked = (int)$row['is_locked']; // Corrected column name
        $id = (int)$row['id'];

        if ($isLocked) {
            echo json_encode(["success" => false, "message" => "Your account is locked. Try again in 3 minutes."]);
        } elseif (password_verify($password, $hashedPassword)) {
            // Reset failed attempts on success
            $resetStmt = $conn->prepare("UPDATE users SET login_failed_attempts = 0, is_locked = 0 WHERE id = ?");
            $resetStmt->bind_param("i", $id);
            $resetStmt->execute();

            echo json_encode([ 
                "success" => true,
                "user" => [
                    "id" => $id,
                    "username" => $row['username'],
                    "email" => $row['email']
                ]
            ]);
        } else {
            $failAttempts++;
            $isLocked = ($failAttempts >= 3) ? 1 : 0;

            $stmtUpdate = $conn->prepare("UPDATE users SET login_failed_attempts = ?, is_locked = ? WHERE id = ?");
            $stmtUpdate->bind_param("iii", $failAttempts, $isLocked, $id);
            $stmtUpdate->execute();

            if ($isLocked) {
                echo json_encode(["success" => false, "message" => "Account locked after 3 failed attempts"]);
            } else {
                echo json_encode(["success" => false, "message" => "Incorrect password. Attempt $failAttempts of 3."]);
            }
        }
    } else {
        echo json_encode(["success" => false, "message" => "User not found"]);
    }

    $stmt->close();
    $conn->close();
}
?>
