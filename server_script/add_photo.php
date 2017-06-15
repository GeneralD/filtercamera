<?php

if( isset($_POST['type']) )
{
	include 'connect.php';
	// Make a new image record and get the type string
	$type = (int) $_POST['type'];

	$session = $m->query("SELECT * from session order by id desc limit 1");
	$session = $session->fetch_assoc();
	$session_id = $session['id'];

	$m->query("INSERT into image(session, type) values($session_id, $type)");
	$photo_id = $m->insert_id;

	//echo $photo_id;

	// Copy the image to the permanent path.
	if(isset($_FILES['theFile']))
	{
		$filename = 'image_' . $photo_id . substr($_FILES['theFile']['name'], strrpos($_FILES['theFile']['name'], '.'));
		move_uploaded_file($_FILES['theFile']['tmp_name'], "uploads/" . $filename);

		/*
		!!! process the image for PDF printing HERE !!!
		*/
		
		echo 1;
	} 
	else echo "\"theFile\" binary data missing";
	
	include 'disconnect.php';
}
else echo "\"type\" field missing from _POST";


?>