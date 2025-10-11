-- Schema for the mini_online_cookbook application
-- Creates the `cookbook` database and tables expected by DBHelper.init()

CREATE DATABASE IF NOT EXISTS `cookbook` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `cookbook`;

-- users table
CREATE TABLE IF NOT EXISTS `users` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(255),
  `username` VARCHAR(255) UNIQUE NOT NULL,
  `pwd_hash` BLOB NOT NULL,
  `salt` BLOB NOT NULL
) ENGINE=InnoDB;

-- recipes table
CREATE TABLE IF NOT EXISTS `recipes` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `user_id` INT,
  `title` VARCHAR(255) NOT NULL,
  `category` VARCHAR(255),
  `ingredients` TEXT,
  `steps` TEXT,
  `tags` VARCHAR(255),
  `image_path` VARCHAR(1024),
  UNIQUE (`user_id`, `title`),
  FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- favorites table
CREATE TABLE IF NOT EXISTS `favorites` (
  `user_id` INT NOT NULL,
  `recipe_id` INT NOT NULL,
  PRIMARY KEY (`user_id`, `recipe_id`),
  FOREIGN KEY (`user_id`) REFERENCES `users`(`id`),
  FOREIGN KEY (`recipe_id`) REFERENCES `recipes`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Seed some sample recipes (these assume a local filesystem path to images)
INSERT IGNORE INTO recipes(user_id, title, category, ingredients, steps, tags, image_path) VALUES
(NULL, 'Sambar', 'South Indian', 'Toor dal\nTamarind\nVegetables\nSambar powder', 'Cook dal\nMake tamarind water\nCook vegetables\nCombine and simmer', 'south,spicy', '/home/ark/Downloads/soo-main/src/image/sambar.jpeg'),
(NULL, 'Biryani', 'Rice', 'Basmati rice\nMeat\nSpices\nYogurt', 'Marinate meat\nCook rice partially\nLayer and steam', 'rice,celebration', '/home/ark/Downloads/soo-main/src/image/biriyani.jpeg'),
(NULL, 'Al Faham Mandhi', 'Middle Eastern', 'Meat\nSpices\nRice', 'Season meat\nCook with rice', 'mandhi,meat', '/home/ark/Downloads/soo-main/src/image/chicken mandhi.jpeg'),
(NULL, 'Cappuccino', 'Beverage', 'Espresso\nMilk\nFoam', 'Pull espresso\nSteam milk\nCombine', 'coffee,drink', '/home/ark/Downloads/soo-main/src/image/cappuccino.jpeg'),
(NULL, 'Chicken Curry', 'Curry', 'Chicken\nOnions\nTomatoes\nSpices', 'Sear onions\nAdd spices and tomatoes\nAdd chicken and simmer', 'chicken,spicy', '/home/ark/Downloads/soo-main/src/image/chicken mandhi.jpeg'),
(NULL, 'Masala Shawaya', 'Snack', 'Flour\nSpices\nOil', 'Mix dough\nFry with spices', 'snack,spicy', ''),
(NULL, 'Alfaham', 'Middle Eastern', 'Chicken\nSpices\nRice', 'Season and roast\nServe with rice', 'alfaham,roast', '/home/ark/Downloads/soo-main/src/image/chicken mandhi.jpeg'),
(NULL, 'Mutton Soup', 'Soup', 'Mutton\nVegetables\nSpices', 'Boil mutton\nAdd vegetables and simmer', 'soup,meat', '');
