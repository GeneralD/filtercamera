<?php
// increment the session ID

include 'connect.php';

$session_old = $m->query("SELECT * from session order by id desc limit 1");
while ($session = $session_old->fetch_assoc())
{
	$session_id = $session['id'];
	$images_used = $m->query("SELECT * from image where session={$session_id} and processed=1");
	$images_unused = $m->query("SELECT * from image where session={$session_id} and processed=0");
	echo "previous session: ";
	echo $session_id;
	
	echo "</br>used: ";
	echo $images_used->num_rows;
	echo "</br>unused: ";
	echo $images_unused->num_rows;
	
	echo "</br></br>";
}


$m->query("INSERT into session VALUES ()");
	
	
$session_new = $m->query("SELECT * from session order by id desc limit 1");
while ($session = $session_new->fetch_assoc())
{
	echo "new session: ";
	echo $session['id'];
}
		




include 'disconnect.php';
?>