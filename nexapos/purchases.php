<?php
require_once "common.php";

$data = loadData();

if ($_SERVER["REQUEST_METHOD"] === "GET") {
    sendJson($data["purchases"]);
}

// ---- POST: record a purchase, increase stock, update purchase price ----
$productName = postText("product_name");
if ($productName === "" || !is_numeric(postText("quantity")) || !is_numeric(postText("price"))) {
    reply(false, "Product, quantity and price are required");
}
$quantity = (int) $_POST["quantity"];
$price = (float) $_POST["price"];
if ($quantity <= 0 || $price <= 0) {
    reply(false, "Quantity and price must be greater than zero");
}
$total = is_numeric(postText("total")) ? (float) $_POST["total"] : $quantity * $price;

$index = findProductIndex($data["products"], $productName);
if ($index === -1) {
    reply(false, "Product does not exist");
}

$data["products"][$index]["quantity"] += $quantity;
$data["products"][$index]["purchase_price"] = $price;
$data["purchases"][] = [
    "id" => nextId($data["purchases"]),
    "product_name" => $data["products"][$index]["name"],
    "quantity" => $quantity,
    "price" => $price,
    "total" => $total,
    "payment_status" => postText("payment_status") === "" ? "Unpaid" : postText("payment_status"),
    "date_time" => date("Y-m-d H:i:s")
];
saveData($data);
reply(true, "Purchase completed successfully");
