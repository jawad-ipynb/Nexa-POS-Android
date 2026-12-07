<?php
require_once "common.php";

$data = loadData();

if ($_SERVER["REQUEST_METHOD"] === "GET") {
    sendJson($data["products"]);
}

// ---- POST ----
$action = postText("action");

if ($action === "add") {
    $name = postText("name");
    if ($name === "" || postText("sale_price") === "" || postText("purchase_price") === ""
            || postText("quantity") === "") {
        reply(false, "Name, prices and quantity are required");
    }
    if (!is_numeric($_POST["sale_price"]) || !is_numeric($_POST["purchase_price"])
            || !is_numeric($_POST["quantity"])) {
        reply(false, "Prices and quantity must be numbers");
    }
    $salePrice = (float) $_POST["sale_price"];
    $purchasePrice = (float) $_POST["purchase_price"];
    $quantity = (int) $_POST["quantity"];
    if ($salePrice <= 0 || $purchasePrice <= 0 || $quantity < 0) {
        reply(false, "Enter valid positive prices and quantity");
    }
    if (findProductIndex($data["products"], $name) !== -1) {
        reply(false, "Product already exists");
    }
    $taxable = in_array(strtolower(postText("taxable")), ["true", "1", "yes", "on"]);
    $data["products"][] = [
        "id" => nextId($data["products"]),
        "name" => $name,
        "category" => postText("category") === "" ? "Other" : postText("category"),
        "sale_price" => $salePrice,
        "purchase_price" => $purchasePrice,
        "quantity" => $quantity,
        "taxable" => $taxable
    ];
    saveData($data);
    reply(true, "Product added successfully");
}

if ($action === "delete") {
    $id = (int) postText("id");
    foreach ($data["products"] as $i => $product) {
        if ($product["id"] === $id) {
            array_splice($data["products"], $i, 1);   // re-indexes so JSON stays an array
            saveData($data);
            reply(true, "Product deleted");
        }
    }
    reply(false, "Product not found");
}

reply(false, "Unknown action");
