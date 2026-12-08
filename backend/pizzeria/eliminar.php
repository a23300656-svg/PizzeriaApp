<?php
header('Content-Type: application/json; charset=utf-8');
include 'conexion.php';

$ids = $_POST['ids'] ?? ''; 

if (!empty($ids)) {
    $listaIds = array_map('intval', explode(',', $ids));
    $idsSeguros = implode(',', $listaIds);
    $sql = "DELETE FROM pedidos WHERE id IN ($idsSeguros)";

    if ($conexion->query($sql)) {
        echo json_encode(["status" => "success", "mensaje" => "Registros eliminados correctamente"]);
    } else {
        echo json_encode(["status" => "error", "mensaje" => "Error al eliminar: " . $conexion->error]);
    }
} else {
    echo json_encode(["status" => "error", "mensaje" => "No se seleccionaron registros"]);
}
$conexion->close();
?>