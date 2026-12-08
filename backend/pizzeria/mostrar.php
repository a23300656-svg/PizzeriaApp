<?php
header('Content-Type: application/json; charset=utf-8');
include 'conexion.php';

$sql = "SELECT * FROM pedidos ORDER BY id DESC";
$resultado = $conexion->query($sql);
$pedidos = array();

while ($fila = $resultado->fetch_assoc()) {
    $pedidos[] = array(
        "id"        => (string)$fila["id"],
        "cliente"   => $fila["cliente"],
        "telefono"  => $fila["telefono"],
        "direccion" => $fila["direccion"],
        "sabor"     => $fila["sabor"],
        "masa"      => $fila["masa"],
        "tamano"    => $fila["tamano"],
        "extras"    => $fila["extras"],
        "fecha"     => $fila["fecha"],
        "hora"      => $fila["hora"],
        "cantidad"  => (string)$fila["cantidad"],
        "total"     => (string)$fila["total"]
    );
}
echo json_encode($pedidos, JSON_UNESCAPED_UNICODE);
$conexion->close();
?>