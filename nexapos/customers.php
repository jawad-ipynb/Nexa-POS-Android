<?php
require_once "common.php";

$data = loadData();

if ($_SERVER["REQUEST_METHOD"] === "GET") {
    sendJson($data["customers"]);
}

// ---- POST: add a customer ----
$name = postText("name");
$phone = postText("phone");
$address = postText("address");
if ($name === "" || $phone === "" || $address === "") {
    reply(false, "Name, phone and address are required");
}
$type = postText("type") === "" ? "Retail" : postText("type");

$data["customers"][] = [
    "id" => nextId($data["customers"]),
    "name" => $name,
    "phone" => $phone,
    "address" => $address,
    "type" => $type
];
saveData($data);
reply(true, "Customer added successfully");
