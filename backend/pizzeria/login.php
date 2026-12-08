<?php
header('Content-Type: application/json; charset=utf-8');
include 'conexion.php';

$usuario  = $_POST['usuario'] ?? '';
$password = $_POST['password'] ?? '';

$stmt = $conexion->prepare("SELECT id, usuario FROM usuarios WHERE usuario = ? AND password = ?");
$stmt->bind_param("ss", $usuario, $password);
$stmt->execute();
$resultado = $stmt->get_result();

if ($fila = $resultado->fetch_assoc()) {
    echo json_encode(["status" => "success", "mensaje" => "Bienvenido " . $fila['usuario'], "usuario" => $fila['usuario']]);
} else {
    echo json_encode(["status" => "error", "mensaje" => "Usuario o contraseña incorrectos"]);
}
$stmt->close();
$conexion->close();
?>