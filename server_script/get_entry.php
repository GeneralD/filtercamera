<?php
// unity uses this to get all the unprocessed images from the DB
// will return an XML list of images in the current session that haven't already been used by unity

include 'connect.php';

// Get oldest session from the DB
$session = $m->query("SELECT * from session order by id desc limit 1");

if ($session && $session->num_rows > 0)
{
	$session = $session->fetch_assoc();
	
	// Create the XML object.
	$xml_root = new SimpleXMLElement('<session></session>');

	// Get all the images for this session.
	$session_id = $session['id'];
	$images = $m->query("SELECT * from image where session={$session_id} and processed=0 order by id asc");
	$session_count = $images->num_rows;
	
	if ($session && $session_count > 0)
	{
		
		$xml_root->addChild('session', $session_id);
		$xml_root->addChild('session_count', $session_count);
		
		$xml_images = $xml_root->addChild('images');
		while ($image = $images->fetch_assoc())
		{
			$xml_image = $xml_images->addChild('image');
			$xml_image->addChild('path', 'uploads/image_' . $image['id'] . '.png');
			$xml_image->addChild('type', $image['type']);
		}
		
		// Mark the group as processed in the DB.
		$m->query("UPDATE image set processed=1 where session={$session_id}");

		// output XML.
		echo $xml_root->asXML();
	}
	else
	{
		echo 0;
	}
}
else
{
	echo "no sessions in DB";
}

include 'disconnect.php';
?>