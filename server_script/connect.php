<?php

/*
if user not already setup in DB, import new user to DB using below code, copy and paste this code into phpmyadmin SQL editor.
NOTE: import DB SQL first so that DB exists before creating user.

GRANT ALL PRIVILEGES ON *.* TO 'cosmic'@'localhost' IDENTIFIED BY PASSWORD '*CE3B768B23E0AFFBA2E2E58A9BB442FFDE108E53' WITH GRANT OPTION;
GRANT ALL PRIVILEGES ON `photo\_app`.* TO 'cosmic'@'localhost' WITH GRANT OPTION;
*/

$m = new mysqli("localhost", "cosmic", "u66nsBj6pXB3nqLc", "photo_app");
if ($m->connect_errno) {
    echo "Failed to connect to MySQL: (" . $m->connect_errno . ") " . $m->connect_error;
    die;
}
?>


