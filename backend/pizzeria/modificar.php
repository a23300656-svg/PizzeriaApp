<?php
header('Content-Type: application/json; charset=utf-8');
include 'conexion.php';

$id        = $_POST['id'] ?? 0;
$cliente   = $_POST['cliente'] ?? '';
$telefono  = $_POST['telefono'] ?? '';
$direccion = $_POST['direccion'] ?? '';
$sabor     = $_POST['sabor'] ?? '';
$masa      = $_POST['masa'] ?? '';
$tamano    = $_POST['tamano'] ?? '';
$extras    = $_POST['extras'] ?? '';
$fecha     = $_POST['fecha'] ?? '';
$hora      = $_POST['hora'] ?? '';
$cantidad  = $_POST['cantidad'] ?? 0;
$total     = $_POST['total'] ?? 0.0;

$stmt = $conexion->prepare("UPDATE pedidos SET cliente=?, telefono=?, direccion=?, sabor=?, masa=?, tamano=?, extras=?, fecha=?, hora=?, cantidad=?, total=? WHERE id=?");
$stmt->bind_param("sssssssssidi", $cliente, $telefono, $direccion, $sabor, $masa, $tamano, $extras, $fecha, $hora, $cantidad, $total, $id);

if ($stmt->execute()) {
    echo json_encode(["status" => "success", "mensaje" => "Pedido actualizado correctamente"]);
} else {
    echo json_encode(["status" => "error", "mensaje" => "Error al actualizar: " . $stmt->error]);
}
$stmt->close();
$conexion->close();
?>