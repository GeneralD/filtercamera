SETUP NOTES:


1: setup WAMP
- instal WAMP with default settings
- copy "photo_app" folder to www directory of WAMP


2: setup database
- start WAMP
- open PhpMyAdmin in browser; http://localhost/phpmyadmin/index.php
- click "import" tab, select "photo_app.sql" file in "photo_app" folder, click "go"
- import new user to DB using below code, copy and paste this code into phpmyadmin SQL editor

GRANT ALL PRIVILEGES ON *.* TO 'cosmic'@'localhost' IDENTIFIED BY PASSWORD '*CE3B768B23E0AFFBA2E2E58A9BB442FFDE108E53' WITH GRANT OPTION;
GRANT ALL PRIVILEGES ON `photo\_app`.* TO 'cosmic'@'localhost' WITH GRANT OPTION;


3: test
- open http://localhost/photo_app/test.html
	enter type interger
	select photo
	click submit
- if 1 is returned, all is OK, check the uploads folder for the image. Check the DB images table


4: server API
- add new photos with http://localhost/photo_app/add_photo.php
	data must be sent with POST and include this info:
	(int) type
	(file) theFile
- get the uploaded images info in XML using http://localhost/photo_app/get_entry.php
- create new session group with http://localhost/photo_app/new_session.php
- reset DB with http://localhost/photo_app/reset.php
