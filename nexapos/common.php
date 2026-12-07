<?php
// Shared helpers for every API file. All other files do: require_once "common.php";

// Never print PHP warnings into the JSON reply (they would break the app's parsing).
ini_set("display_errors", "0");
error_reporting(E_ALL);

// Dates in sales/purchases use Pakistan time instead of the server default.
date_default_timezone_set("Asia/Karachi");

define("DATA_FILE", __DIR__ . "/data.json");

// Read data.json and return it as a PHP array with the keys
// products, customers, sales and purchases.
function loadData() {
    $empty = ["products" => [], "customers" => [], "sales" => [], "purchases" => []];
    if (!file_exists(DATA_FILE)) {
        return $empty;
    }
    $text = file_get_contents(DATA_FILE);
    $data = json_decode($text, true);
    if (!is_array($data)) {
        return $empty;
    }
    // make sure every list exists even if the file was edited by hand
    foreach ($empty as $key => $list) {
        if (!isset($data[$key]) || !is_array($data[$key])) {
            $data[$key] = [];
        }
    }
    return $data;
}

// Write the whole array back to data.json.
function saveData($data) {
    file_put_contents(DATA_FILE, json_encode($data, JSON_PRETTY_PRINT), LOCK_EX);
}

// Print any array as JSON and stop the script.
function sendJson($array) {
    header("Content-Type: application/json");
    echo json_encode($array);
    exit;
}

// Shortcut for every POST reply: {"success":true/false,"message":"..."}
function reply($success, $message) {
    sendJson(["success" => $success, "message" => $message]);
}

// Next free id for a list (highest id + 1).
function nextId($list) {
    $max = 0;
    foreach ($list as $item) {
        if (isset($item["id"]) && $item["id"] > $max) {
            $max = $item["id"];
        }
    }
    return $max + 1;
}

// Return the index of the product with this name (case-insensitive), or -1.
function findProductIndex($products, $name) {
    foreach ($products as $i => $product) {
        if (strcasecmp($product["name"], trim($name)) === 0) {
            return $i;
        }
    }
    return -1;
}

// Read a POST field as trimmed text ("" when missing).
function postText($key) {
    return isset($_POST[$key]) ? trim($_POST[$key]) : "";
}
