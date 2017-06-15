<?php
// reset the DB

include 'connect.php';

$m->query("DELETE FROM `image`");
$m->query("ALTER TABLE `image` AUTO_INCREMENT = 1");
$m->query("DELETE FROM `session`");
$m->query("ALTER TABLE `session` AUTO_INCREMENT = 1");

$session = $m->query("SELECT * from session");

if ($session && $session->num_rows == 0)
{
	$m->query("INSERT into session(id) values(1)");
	
	
	$session = $m->query("SELECT * from session");

	if ($session && $session->num_rows == 1)
	{
		echo "reset OK";
	}
	else
	{
		echo "reset error: couldn't insert default row";
	}
}
else
{
	echo "reset error: couldn't delete old rows";
}

include 'disconnect.php';
?>