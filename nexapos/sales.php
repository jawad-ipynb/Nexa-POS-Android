<?php
require_once "common.php";

$data = loadData();

if ($_SERVER["REQUEST_METHOD"] === "GET") {
    sendJson($data["sales"]);
}

// ---- POST: record a sale and reduce the stock ----
$productName = postText("product_name");
if ($productName === "" || !is_numeric(postText("quantity")) || !is_numeric(postText("price"))) {
    reply(false, "Product, quantity and price are required");
}
$quantity = (int) $_POST["quantity"];
$price = (float) $_POST["price"];
$discount = is_numeric(postText("discount")) ? (int) $_POST["discount"] : 0;
$total = is_numeric(postText("total")) ? (float) $_POST["total"] : $quantity * $price * (100 - $discount) / 100;
if ($quantity <= 0 || $price <= 0 || $discount < 0 || $discount > 100) {
    reply(false, "Invalid quantity, price or discount");
}

$index = findProductIndex($data["products"], $productName);
if ($index === -1) {
    reply(false, "Product does not exist");
}
if ($data["products"][$index]["quantity"] < $quantity) {
    reply(false, "Not enough stock");
}

$data["products"][$index]["quantity"] -= $quantity;
$data["sales"][] = [
    "id" => nextId($data["sales"]),
    "product_name" => $data["products"][$index]["name"],
    "customer_name" => postText("customer_name") === "" ? "Walk-in customer" : postText("customer_name"),
    "quantity" => $quantity,
    "price" => $price,
    "discount" => $discount,
    "total" => $total,
    "payment_method" => postText("payment_method") === "" ? "Cash" : postText("payment_method"),
    "date_time" => date("Y-m-d H:i:s")
];
saveData($data);
reply(true, "Sale completed successfully");
