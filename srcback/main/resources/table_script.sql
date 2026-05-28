
drop database if exists grocery_sync_db;

create database grocery_sync_db;

use grocery_sync_db;

CREATE TABLE role(
    id INT PRIMARY KEY,
    name VARCHAR(10) UNIQUE
);

INSERT INTO role VALUES (1,'ROLE_ADMIN');
INSERT INTO role VALUES (2,'ROLE_USER');

CREATE TABLE user(
    id INT AUTO_INCREMENT,
    name VARCHAR(50),
    phone CHAR(10),
    email VARCHAR(30),
    password VARCHAR(100),
    address VARCHAR(100),
    role_id INT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_users PRIMARY KEY(id),
    CONSTRAINT uq_users_email UNIQUE(email),
    CONSTRAINT uq_users_phone UNIQUE(phone),
    CONSTRAINT fk_user_role FOREIGN KEY (role_id) REFERENCES role(id)
);

ALTER TABLE user AUTO_INCREMENT = 1000;

CREATE TABLE shopping_list(
    id INT AUTO_INCREMENT,
    user_id INT NOT NULL,
    name VARCHAR(30),
    tag VARCHAR(20),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_shopping_list PRIMARY KEY(id), 
    CONSTRAINT fk_shopping_list_user FOREIGN KEY(user_id) REFERENCES user(id)
);

ALTER TABLE shopping_list AUTO_INCREMENT = 2000;

CREATE TABLE product(
    id INT AUTO_INCREMENT,
    name VARCHAR(30),
    description VARCHAR(255),
    category VARCHAR(30),
    sub_category VARCHAR(30),
    brand VARCHAR(20),
    nutrition_information VARCHAR(500),
    allergen_warnings VARCHAR(500),
    ingredients_list VARCHAR(500),
    health_score INT CHECK (health_score>=0 and health_score<=100),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_product PRIMARY KEY(id)
    
);

ALTER TABLE product AUTO_INCREMENT = 3000;

CREATE TABLE store(
    id INT AUTO_INCREMENT,
    name VARCHAR(30),
    location VARCHAR(30),
    admin_id INT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_store PRIMARY KEY(id),
    CONSTRAINT fk_store_admin FOREIGN KEY(admin_id) REFERENCES user(id)
);

ALTER TABLE store AUTO_INCREMENT = 4000;

CREATE TABLE shopping_list_item(
    id INT AUTO_INCREMENT,
    shopping_list_id INT,
    product_id INT,
    quantity INT,
    notification_threshold INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_shopping_list_item PRIMARY KEY(id),
    CONSTRAINT fk_shopping_list_item_shopping_list FOREIGN KEY(shopping_list_id) REFERENCES shopping_list(id),
    CONSTRAINT fk_shopping_list_item_product FOREIGN KEY(product_id) REFERENCES product(id)
);

ALTER TABLE shopping_list_item AUTO_INCREMENT = 5000;

CREATE TABLE purchase_list(
    id INT AUTO_INCREMENT,
    user_id INT,
    total_amount INT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT pk_purchase_list PRIMARY KEY(id),
    CONSTRAINT fk_purchase_list_user FOREIGN KEY(user_id) REFERENCES user(id)
);

ALTER TABLE purchase_list AUTO_INCREMENT = 6000;

CREATE TABLE promotion(
    id INT AUTO_INCREMENT,
    name VARCHAR(30),
    description VARCHAR(255),
    type VARCHAR(20),
    store_id INT,
    percentage DECIMAL(3,1),
    is_seasonal BOOLEAN DEFAULT FALSE,
    is_deleted BOOLEAN DEFAULT FALSE,
    start_date DATETIME,
    end_date DATETIME,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_promotion PRIMARY KEY(id),
    CONSTRAINT fk_store foreign key(store_id) references store(id)
);
ALTER TABLE promotion AUTO_INCREMENT = 9000;
CREATE TABLE inventory_item(
    id INT AUTO_INCREMENT,
    product_id INT,
    store_id INT,
    price INT,
    stock INT,
    promotion_id INT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    stock_updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
	rating DECIMAL(2,1),
    CONSTRAINT pk_inventory_item PRIMARY KEY(id),
    CONSTRAINT pk_inventory_item_product FOREIGN KEY(product_id) REFERENCES product(id),
    CONSTRAINT pk_inventory_item_store FOREIGN KEY(store_id) REFERENCES store(id),
    CONSTRAINT pk_inventory_item_promotion FOREIGN KEY(promotion_id) REFERENCES promotion(id),
    CONSTRAINT uq_inv_item_prod_store UNIQUE(product_id,store_id),
    CONSTRAINT rating_ck check(rating<=5.0)
);

ALTER TABLE inventory_item AUTO_INCREMENT = 7000;

CREATE TABLE delivery_schedule(
	id INT PRIMARY KEY AUTO_INCREMENT,
	store_id INT,
	purchase_list_id INT,
	date DATE,
	start_time TIME,
	end_time TIME,
	status VARCHAR(20),
	type VARCHAR(20),
	created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
	updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
	
	CONSTRAINT fk_schedule_store FOREIGN KEY(store_id) REFERENCES store(id),
	CONSTRAINT fk_schedule_purch_list FOREIGN KEY(purchase_list_id) REFERENCES purchase_list(id)
);

ALTER TABLE delivery_schedule AUTO_INCREMENT = 60000;

CREATE TABLE purchase_list_item(
    id INT AUTO_INCREMENT,
    inventory_item_id INT,
    quantity INT,
    price_at_purchase DECIMAL(10,2),
    purchase_list_id INT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
	promotion_id INT,
	delivery_schedule_id INT,
    CONSTRAINT pk_purchase_list_item PRIMARY KEY(id),
    CONSTRAINT fk_purchase_list_item_inv_item FOREIGN KEY(inventory_item_id) REFERENCES inventory_item(id),
    CONSTRAINT fk_purchase_list_item_purchase_list FOREIGN KEY(purchase_list_id) REFERENCES purchase_list(id),
    CONSTRAINT fk_promotion FOREIGN KEY(promotion_id) references promotion(id),
    CONSTRAINT fk_purchase_list_item_schedule FOREIGN KEY(delivery_schedule_id) REFERENCES delivery_schedule(id)
);

ALTER TABLE purchase_list_item AUTO_INCREMENT = 8000;



CREATE TABLE favourite(
    id INT AUTO_INCREMENT,
    user_id INT,
    product_id INT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_favourite PRIMARY KEY(id),
    CONSTRAINT fk_favourite_user FOREIGN KEY(user_id) REFERENCES user(id),
    CONSTRAINT fk_favourite_product FOREIGN KEY(product_id) REFERENCES product(id),
    CONSTRAINT uq_fav_user_prod UNIQUE(user_id,product_id)
);

ALTER TABLE favourite AUTO_INCREMENT = 10000;



CREATE TABLE notification(
    id INT AUTO_INCREMENT,
    user_id INT,
    type VARCHAR(20),
    message VARCHAR(255),
    delivery_schedule_id INT,
    inventory_item_id INT,
    expiration DATETIME,
    is_read BOOLEAN DEFAULT FALSE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_notification PRIMARY KEY(id),
    CONSTRAINT fk_notification_user FOREIGN KEY(user_id) REFERENCES user(id),
    CONSTRAINT fk_notification_schedule FOREIGN KEY(delivery_schedule_id) REFERENCES delivery_schedule(id),
    CONSTRAINT fk_notification_inventory FOREIGN KEY(inventory_item_id) REFERENCES inventory_item(id)

);

ALTER TABLE notification AUTO_INCREMENT = 20000;

CREATE TABLE price_history(
    id INT AUTO_INCREMENT,
    inventory_item_id INT,
    price INT,
    type VARCHAR(15),
    recorded_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_price_history PRIMARY KEY(id),
    CONSTRAINT fk_history_inv_item FOREIGN KEY(inventory_item_id) REFERENCES inventory_item(id)
);

ALTER TABLE price_history AUTO_INCREMENT = 30000;

CREATE TABLE inventory_change_log(
	id INT AUTO_INCREMENT,
	inventory_item_id INT,
	old_stock INT,
	old_price INT,
	new_stock INT,
	new_price INT,
	recorded_at DATETIME DEFAULT CURRENT_TIMESTAMP,
	
	CONSTRAINT pk_change_log PRIMARY KEY(id),
	CONSTRAINT fk_change_log_inv_item FOREIGN KEY(inventory_item_id) REFERENCES inventory_item(id)
);

ALTER TABLE inventory_change_log AUTO_INCREMENT = 40000;

CREATE TABLE delivery_slot(
	id INT PRIMARY KEY AUTO_INCREMENT,
	store_id INT,
	day_of_week INT,
	start_time TIME,
	end_time TIME,
	
	CONSTRAINT fk_slot_store FOREIGN KEY(store_id) REFERENCES store(id)
);

ALTER TABLE delivery_slot AUTO_INCREMENT = 50000;

ALTER TABLE delivery_schedule AUTO_INCREMENT = 60000;
create table tag(
	id int primary key auto_increment,
	name varchar(100) unique not null,
	created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
ALTER TABLE tag AUTO_INCREMENT =70000;

CREATE TABLE product_tag(
	
	product_id int,
	tag_id int,
	CONSTRAINT pk_product_tag PRIMARY KEY (product_id,tag_id),
	CONSTRAINT fk_product FOREIGN KEY(product_id) REFERENCES product(id),
	CONSTRAINT fk_tag_product FOREIGN KEY(tag_id) REFERENCES tag(id),
	created_at DATETIME DEFAULT CURRENT_TIMESTAMP

	
);
ALTER TABLE product_tag AUTO_INCREMENT=80000;

CREATE TABLE user_tag(
	
	user_id int,
	tag_id int,
	CONSTRAINT pk_user_tag PRIMARY KEY (user_id,tag_id),
	CONSTRAINT fk_user FOREIGN KEY(user_id) REFERENCES user(id),
	CONSTRAINT fk_tag_user FOREIGN KEY(tag_id) REFERENCES tag(id),
	created_at DATETIME DEFAULT CURRENT_TIMESTAMP

	
);
ALTER TABLE user_tag AUTO_INCREMENT=90000;



CREATE TABLE budget (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id INTEGER NOT NULL,
    budget_amount DECIMAL(10,2),
    budget_type VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_budget_user FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
);

ALTER TABLE budgets AUTO_INCREMENT=100000;

CREATE TABLE shopping_list_sharing(
	
	id BIGINT PRIMARY KEY AUTO_INCREMENT,
	shopping_list_id INT NOT NULL,
	user_id int NOT NULL,
	permission enum('READ','UPDATE') NOT NULL,
	created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
	updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
	CONSTRAINT fk_sharing_shopping_list FOREIGN KEY (shopping_list_id) references shopping_list(id),
	CONSTRAINT fk_sharing_user FOREIGN KEY (user_id) references user(id),
	CONSTRAINT uq_sharing_user_shopping UNIQUE(user_id,shopping_list_id)
	
);
alter table shopping_list_sharing AUTO_INCREMENT=110000;

CREATE TABLE notes(
	
	id BIGINT AUTO_INCREMENT PRIMARY KEY,
	user_id INT not null,
	shopping_list_item_id int not null,
	note VARCHAR(250),
	created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
	CONSTRAINT fk_notes_user FOREIGN KEY (user_id) REFERENCES user(id),
	CONSTRAINT fk_notes_shopping_list_item FOREIGN KEY (shopping_list_item_id) REFERENCES shopping_list_item(id)
);
alter table notes AUTO_INCREMENT=120000;

CREATE TABLE shopping_list_item_log(
	
	id INT AUTO_INCREMENT PRIMARY KEY,
	user_id INT not null,
	shopping_list_item_id int not null,
	action enum('ADD','UPDATE','DELETE','ADD_NOTE','DELETE_NOTE','EDIT_NOTE'),
	recurring_list_log boolean default false,
	created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
	
	CONSTRAINT fk_log_user FOREIGN KEY (user_id) REFERENCES user(id),
	CONSTRAINT fk_log_shopping_list_item FOREIGN KEY (shopping_list_item_id) REFERENCES shopping_list_item(id)

	
);
alter table shopping_list_item_log drop foreign key  fk_log_shopping_list_item;
alter table shopping_list_item_log add constraint fk_log_shopping_list_item FOREIGN KEY (shopping_list_item_id) REFERENCES shopping_list_item(id) on delete cascade;

alter table notes drop foreign key fk_notes_shopping_list_item;
alter table notes add constraint fk_notes_shopping_list_item foreign key (shopping_list_item_id) references shopping_list_item(id) on delete cascade;

alter table shopping_list_item_log AUTO_INCREMENT=130000;



INSERT INTO tag(name) values("Gluten-free");
INSERT INTO tag(name) values("Vegan");
INSERT INTO tag(name) values("Organic");
INSERT INTO tag(name) values("Low-sugar");
INSERT INTO tag(name) values("Dairy-Free");
INSERT INTO tag(name) values("High-Protein");
INSERT INTO tag(name) values("Fresh");

INSERT INTO user(name,phone,email,password,role_id)
VALUES('Target Admin','9999999999','admin@target.com','$2a$10$A/8481KC06ezE5gjUoFNNeJvAGASmcm9ppjkAOanx6eymGvyVTwpu',1);
INSERT INTO user(name,phone,email,password,role_id)
VALUES('Walmart Admin','8888888888','admin@walmart.com','$2a$10$ZTzodUm5W1KLgBe3tuRzOe03Q4ABPJm4zWRlHQcr59.O4mjrYewPq',1);

INSERT INTO user(name,phone,email,password,role_id)
VALUES('Nizam','7777777777','nizam@gs.com','$2a$10$KvG1bBq4FyzxQYth.NWu.um77jNyh9WiyFJFs46JhMba06bY3DrR2',2);
INSERT INTO user(name,phone,email,password,role_id)
VALUES('Priya','6666666666','priya@gs.com','$2a$10$CQTAZa9vaP8uvieSilnxjuhUPVSIG9vPRQMGH0QPj1BJZOrO.08sO',2);
INSERT INTO user(name,phone,email,password,role_id)
VALUES('Maniesh','5555555555','maniesh@gs.com','$2a$10$h2Zf3LgvY9eB3V0R9mNJreRzNpD00ajf2y2m4aOf2mz6K6tnK1Cce',2);
INSERT INTO user(name,phone,email,password,role_id)
VALUES('Monesha','4444444444','monesha@gs.com','$2a$10$QxIcx5orDqKvpK8fmD.n8OhjaIR4crrvUONfrE8Pt9OgzjUcvSPbe',2);
INSERT INTO user(name,phone,email,password,role_id)
VALUES('Manya','3333333333','manya@gs.com','$2a$10$tPe6DcMi7XPQpYJlKXgK5e8fWRe2BdgnVK0CN97vyDtPpUAmDA0nu',2);

INSERT INTO store(name,location,admin_id) 
VALUES('Target','Chicago',1000);
INSERT INTO store(name,location,admin_id) 
VALUES('Walmart','Chicago',1001);
INSERT INTO store(name,location) 
VALUES('Costco','Chicago');

INSERT INTO product(name,description,category,sub_category,brand,nutrition_information,allergen_warnings,ingredients_list,health_score) 
VALUES('Tomato','Fresh red tomatoes','Food','Vegetable','SK Foods','Vitamin c rich','None','Tomato',95);
INSERT INTO product(name,description,category,sub_category,brand,nutrition_information,allergen_warnings,ingredients_list,health_score)  
VALUES('Potato','Organic potatoes','Food','Vegetable','SK Foods','High in carbs','None','Potato',75);
INSERT INTO product(name,description,category,sub_category,brand,nutrition_information,allergen_warnings,ingredients_list,health_score)  
VALUES('Onion','Fresh onions','Food','Vegetable','SK Foods','Antioxidants','None','Onion',85);

INSERT INTO product(name, description, category, sub_category, brand, nutrition_information, allergen_warnings, ingredients_list,health_score)
VALUES('Apple', 'Fresh apples', 'Food', 'Fruits', 'Kashmir Fresh','Fiber rich', 'None', 'Apple',90);
INSERT INTO product(name, description, category, sub_category, brand, nutrition_information, allergen_warnings, ingredients_list,health_score)
VALUES('Banana', 'Ripe bananas', 'Food', 'Fruits', 'Organic Farms','Potassium rich', 'None', 'Banana',85);
INSERT INTO product(name, description, category, sub_category, brand, nutrition_information, allergen_warnings, ingredients_list,health_score)
VALUES('Milk 1L', 'Full cream milk', 'Food', 'Dairy', 'Amul','Calcium rich', 'Contains lactose', 'Milk',98);

INSERT INTO product(name, description, category, sub_category, brand, nutrition_information, allergen_warnings, ingredients_list,health_score)
VALUES('Butter 500g', 'Salted butter', 'Food', 'Dairy', 'Amul','Fat rich', 'Dairy allergy', 'Milk cream',65);

INSERT INTO product(name, description, category, sub_category, brand, nutrition_information, allergen_warnings, ingredients_list,health_score)
VALUES('Bread', 'Whole wheat bread', 'Food', 'Bakery', 'Britannia', 'Fiber rich', 'Gluten', 'Wheat flour, yeast',78);
INSERT INTO product(name, description, category, sub_category, brand, nutrition_information, allergen_warnings, ingredients_list,health_score)
VALUES('Cake', 'Chocolate cake', 'Food', 'Bakery', 'Monginis','Sugar rich', 'Egg, gluten', 'Flour, sugar, cocoa',30);

INSERT INTO product(name, description, category, sub_category, brand, nutrition_information, allergen_warnings, ingredients_list,health_score)
VALUES('Rice 5kg', 'Premium basmati rice', 'Food', 'Grains', 'India Gate', 'Carbs rich', 'None', 'Rice',75);
INSERT INTO product(name, description, category, sub_category, brand, nutrition_information, allergen_warnings, ingredients_list,health_score)
VALUES('Wheat Flour 5kg', 'Whole wheat flour', 'Food', 'Grains', 'Aashirvaad', 'Fiber rich', 'Gluten', 'Wheat',76);
INSERT INTO product(name, description, category, sub_category, brand, nutrition_information, allergen_warnings, ingredients_list,health_score)
VALUES('Sunflower Oil 1L', 'Refined oil', 'Food', 'Oil', 'Fortune','Fat content', 'None', 'Sunflower oil',60);

INSERT INTO product(name, description, category, sub_category, brand)
VALUES('Samsung microwave', 'Smart solo oven', 'Electronics', 'Appliances', 'Samsung');

INSERT INTO product(name, description, category, sub_category, brand)
VALUES('JBL Speaker', 'Bluetooth portable speaker', 'Electronics', 'Audio', 'JBL');

INSERT INTO product(name,description,category,sub_category,brand)  
VALUES('LG Tv 55inch','Latest QNED Smart Tv','Electronics','Television','LG');
INSERT INTO product(name,description,category,sub_category,brand)  
VALUES('Panasonic Sound Bar','Dolby Atmos Sound bar','Electronics','Speakers','Panasonic');


INSERT INTO product 
(name, description, category, sub_category, brand, nutrition_information, allergen_warnings, ingredients_list, health_score, created_at)
VALUES


-- Weekly Essentials

('Eggs Pack of 12', 'Farm fresh eggs', 'Food', 'Poultry', 'Suguna', 'High protein', 'Egg', 'Eggs', 92, NOW()),

-- Party Supplies
('Potato Chips', 'Crispy salted potato chips', 'Food', 'Snacks', 'Lays', 'High carbs, high fat', 'May contain milk', 'Potatoes, vegetable oil, salt', 40, NOW()),
('Cola Drink 2L', 'Carbonated soft drink', 'Beverages', 'Soft Drinks', 'Coca-Cola', 'High sugar', 'None', 'Carbonated water, sugar, caramel color, caffeine', 20, NOW());

 

INSERT INTO product_tag (product_id,tag_id) values(3000,70000);
INSERT INTO product_tag (product_id,tag_id) values(3000,70001);
INSERT INTO product_tag (product_id,tag_id) values(3000,70006);
INSERT INTO product_tag (product_id,tag_id) values(3001,70000);
INSERT INTO product_tag (product_id,tag_id) values(3001,70006);
INSERT INTO product_tag (product_id,tag_id) values(3002,70000);
INSERT INTO product_tag (product_id,tag_id) values(3002,70006);
INSERT INTO product_tag (product_id,tag_id) values(3003,70000);
INSERT INTO product_tag (product_id,tag_id) values(3003,70001);
INSERT INTO product_tag (product_id,tag_id) values(3003,70006);
INSERT INTO product_tag (product_id,tag_id) values(3003,70004);
INSERT INTO product_tag (product_id,tag_id) values(3004,70000);
INSERT INTO product_tag (product_id,tag_id) values(3004,70006);
INSERT INTO product_tag (product_id,tag_id) values(3004,70004);
INSERT INTO product_tag (product_id,tag_id) values(3005,70002);
INSERT INTO product_tag (product_id,tag_id) values(3005,70006);
INSERT INTO product_tag (product_id,tag_id) values(3006,70006); 
INSERT INTO product_tag (product_id,tag_id) values(3006,70005);
INSERT INTO product_tag (product_id,tag_id) values(3007,70002);
INSERT INTO product_tag (product_id,tag_id) values(3007,70006);


INSERT INTO inventory_item

  (id, product_id, store_id, price, stock, promotion_id, stock_updated_at)

VALUES

(7000, 3000, 4000, 40, 130, NULL, '2026-04-01 08:00:00'),

(7001, 3001, 4000, 30, 210, NULL, '2026-04-10 08:00:00'),

(7002, 3002, 4000, 35, 85, NULL, '2026-04-20 08:00:00'),

(7003, 3003, 4000, 120, 62, NULL, '2026-03-15 08:00:00'),

(7004, 3004, 4000, 60, 95, NULL, '2026-03-20 08:00:00'),

(7005, 3005, 4000, 85, 155, NULL, '2026-04-25 08:00:00'),

(7006, 3006, 4000, 110, 72, NULL, '2026-03-10 08:00:00'),

(7007, 3007, 4000, 55, 105, NULL, '2026-04-22 08:00:00'),

(7008, 3008, 4000, 250, 42, NULL, '2026-04-18 08:00:00'),

(7009, 3009, 4000, 480, 58, NULL, '2026-03-25 08:00:00'),

(7010, 3010, 4000, 420, 67, NULL, '2026-04-05 08:00:00'),

(7011, 3011, 4000, 180, 83, NULL, '2026-04-15 08:00:00'),

(7012, 3012, 4000, 8500, 22, NULL, '2026-04-20 08:00:00'),

(7013, 3013, 4000, 3200, 16, NULL, '2026-04-18 08:00:00'),

(7014, 3000, 4001, 42, 105, NULL, '2026-04-02 08:00:00'),

(7015, 3001, 4001, 28, 185, NULL, '2026-04-11 08:00:00'),

(7016, 3002, 4001, 33, 92, NULL, '2026-03-18 08:00:00'),

(7017, 3003, 4001, 115, 77, NULL, '2026-04-21 08:00:00'),

(7018, 3004, 4001, 58, 112, NULL, '2026-04-22 08:00:00'),

(7019, 3005, 4001, 88, 143, NULL, '2026-04-24 08:00:00'),

(7020, 3006, 4001, 105, 63, NULL, '2026-03-12 08:00:00'),

(7021, 3007, 4001, 52, 125, NULL, '2026-04-23 08:00:00'),

(7022, 3008, 4001, 260, 32, NULL, '2026-04-19 08:00:00'),

(7023, 3009, 4001, 470, 73, NULL, '2026-04-20 08:00:00'),

(7024, 3010, 4001, 415, 58, NULL, '2026-03-28 08:00:00'),

(7025, 3011, 4001, 175, 88, NULL, '2026-04-14 08:00:00'),

(7026, 3012, 4002, 8200, 26, NULL, '2026-04-19 08:00:00'),

(7027, 3013, 4002, 3100, 19, NULL, '2026-04-17 08:00:00'),

(7028, 3014, 4002, 52000, 11, NULL, '2026-04-10 08:00:00'),

(7029, 3015, 4002, 12000, 13, NULL, '2026-04-12 08:00:00'),

(7030, 3003, 4002, 125, 53, NULL, '2026-03-22 08:00:00'),

(7031, 3005, 4002, 90, 82, NULL, '2026-04-16 08:00:00'),

(7032, 3007, 4002, 58, 63, NULL, '2026-04-08 08:00:00'),

(7033, 3008, 4002, 270, 27, NULL, '2026-04-20 08:00:00'),

(7034, 3000, 4002, 45, 73, NULL, '2026-03-19 08:00:00'),

(7035, 3011, 4002, 185, 57, NULL, '2026-03-30 08:00:00');









INSERT INTO delivery_slot(store_id,day_of_week,start_time,end_time) VALUES(4000,1,'14:00:00','15:00:00');
INSERT INTO delivery_slot(store_id,day_of_week,start_time,end_time) VALUES(4000,1,'16:00:00','17:00:00');
INSERT INTO delivery_slot(store_id,day_of_week,start_time,end_time) VALUES(4000,2,'14:00:00','15:00:00');
INSERT INTO delivery_slot(store_id,day_of_week,start_time,end_time) VALUES(4000,2,'16:00:00','17:00:00');
INSERT INTO delivery_slot(store_id,day_of_week,start_time,end_time) VALUES(4000,3,'14:00:00','15:00:00');
INSERT INTO delivery_slot(store_id,day_of_week,start_time,end_time) VALUES(4000,3,'16:00:00','17:00:00');

INSERT INTO delivery_slot(store_id,day_of_week,start_time,end_time) VALUES(4001,2,'14:00:00','15:00:00');
INSERT INTO delivery_slot(store_id,day_of_week,start_time,end_time) VALUES(4001,2,'16:00:00','17:00:00');
INSERT INTO delivery_slot(store_id,day_of_week,start_time,end_time) VALUES(4001,4,'14:00:00','15:00:00');
INSERT INTO delivery_slot(store_id,day_of_week,start_time,end_time) VALUES(4001,4,'16:00:00','17:00:00');
INSERT INTO delivery_slot(store_id,day_of_week,start_time,end_time) VALUES(4001,5,'14:00:00','15:00:00');
INSERT INTO delivery_slot(store_id,day_of_week,start_time,end_time) VALUES(4001,5,'16:00:00','17:00:00');

INSERT INTO shopping_list(user_id,name) VALUES(1002,'Weekend shopping');
INSERT INTO shopping_list(user_id,name) VALUES(1002,'Electronics');

INSERT INTO shopping_list_item(shopping_list_id,product_id,quantity) VALUES(2000,3000,5);
INSERT INTO shopping_list_item(shopping_list_id,product_id,quantity) VALUES(2000,3001,7);
INSERT INTO shopping_list_item(shopping_list_id,product_id,quantity) VALUES(2000,3005,2);
INSERT INTO shopping_list_item(shopping_list_id,product_id,quantity) VALUES(2000,3006,2);
INSERT INTO shopping_list_item(shopping_list_id,product_id,quantity) VALUES(2000,3011,1);

INSERT INTO shopping_list_item(shopping_list_id,product_id,quantity) VALUES(2001,3013,1);
INSERT INTO shopping_list_item(shopping_list_id,product_id,quantity) VALUES(2001,3015,1);

INSERT INTO promotion

  (id, name, description, type, store_id, percentage, is_seasonal, start_date, end_date)

VALUES

(9000,'Veggie Flat Jan','Jan flat discount on veggies','FLAT_DISCOUNT',4000,10.0,0,'2026-01-01 00:00:00','2026-02-28 23:59:59'),

(9001,'Fruit B1G1 Feb','Feb buy1get1 fruits','BUY_1_GET_1',4000,50.0,0,'2026-02-01 00:00:00','2026-03-31 23:59:59'),

(9002,'Dairy Saver Ongoing','Ongoing milk & butter deal','BUY_2_GET_OFF',4000,15.0,0,'2026-04-01 00:00:00','2026-06-30 23:59:59'),

(9003,'Summer Grain Ongoing','Seasonal grain sale','FLAT_DISCOUNT',4000,8.0,1,'2026-04-15 00:00:00','2026-07-15 23:59:59'),

(9010,'Oil B3 Upcoming','Upcoming sunflower oil deal','BUY_3_GET_OFF',4000,12.0,0,'2026-06-01 00:00:00','2026-07-31 23:59:59'),

(9013,'Veggie Spring Ongoing','Spring veggie discount','FLAT_DISCOUNT',4000,10.0,1,'2026-05-01 00:00:00','2026-06-15 23:59:59'),

(9004,'Onion Drop Expired','Expired onion promo','FLAT_DISCOUNT',4001,12.0,0,'2026-01-15 00:00:00','2026-03-15 23:59:59'),

(9005,'Butter B3 Ongoing','Buy 3 get off butter ongoing','BUY_3_GET_OFF',4001,20.0,0,'2026-04-01 00:00:00','2026-06-01 23:59:59'),

(9006,'Bakery Bundle Ongoing','Bread & cake deal','BUY_2_GET_OFF',4001,10.0,0,'2026-04-10 00:00:00','2026-06-10 23:59:59'),

(9011,'Milk B1G1 Ongoing','Buy 1 get 1 on milk','BUY_1_GET_1',4001,50.0,0,'2026-05-01 00:00:00','2026-06-30 23:59:59'),

(9014,'Rice Upcoming','Upcoming rice festival deal','FLAT_DISCOUNT',4001,7.0,1,'2026-06-01 00:00:00','2026-08-31 23:59:59'),

(9015,'Wheat Expired','Expired wheat promo','BUY_2_GET_OFF',4001,9.0,0,'2026-01-01 00:00:00','2026-02-28 23:59:59'),

(9007,'Electronics Ongoing','Flat discount on electronics','FLAT_DISCOUNT',4002,5.0,0,'2026-04-01 00:00:00','2026-06-30 23:59:59'),

(9008,'Speaker B1G1 Ongoing','Buy 1 get 1 JBL','BUY_1_GET_1',4002,50.0,0,'2026-04-15 00:00:00','2026-05-31 23:59:59'),

(9009,'TV Mega Ongoing','Seasonal LG TV deal','BUY_2_GET_OFF',4002,7.0,1,'2026-05-01 00:00:00','2026-07-31 23:59:59'),

(9012,'Soundbar B3 Upcoming','Upcoming soundbar deal','BUY_3_GET_OFF',4002,10.0,0,'2026-06-01 00:00:00','2026-07-01 23:59:59'),

(9016,'Microwave Expired','Expired microwave flash deal','FLAT_DISCOUNT',4002,8.0,0,'2026-02-01 00:00:00','2026-03-31 23:59:59');




UPDATE inventory_item SET promotion_id = 9013 WHERE id IN (7000,7001,7002);  -- Veggie Spring @ 4000

UPDATE inventory_item SET promotion_id = 9002 WHERE id IN (7005,7006);       -- Dairy Saver @ 4000

UPDATE inventory_item SET promotion_id = 9003 WHERE id IN (7009,7010);       -- Summer Grain @ 4000

UPDATE inventory_item SET promotion_id = 9005 WHERE id = 7020;               -- Butter @ 4001

UPDATE inventory_item SET promotion_id = 9006 WHERE id IN (7021,7022);       -- Bakery @ 4001

UPDATE inventory_item SET promotion_id = 9011 WHERE id = 7019;               -- Milk @ 4001

UPDATE inventory_item SET promotion_id = 9007 WHERE id IN (7026,7029);       -- Electronics @ 4002

UPDATE inventory_item SET promotion_id = 9008 WHERE id = 7027;               -- JBL @ 4002

UPDATE inventory_item SET promotion_id = 9009 WHERE id = 7028;               -- LG TV @ 4002



INSERT INTO purchase_list (id, user_id, total_amount, created_at) VALUES

(6000, 1002, 0, '2026-01-05 09:47:00'),

(6001, 1004, 0, '2026-01-06 10:18:00'),

(6002, 1005, 0, '2026-01-07 17:42:00'),

(6003, 1004, 0, '2026-01-08 12:14:00'),

(6004, 1006, 0, '2026-01-09 16:03:00'),

(6005, 1004, 0, '2026-01-10 18:51:00'),

(6006, 1002, 0, '2026-01-11 17:08:00'),

(6007, 1003, 0, '2026-01-12 14:26:00'),

(6008, 1004, 0, '2026-01-13 09:02:00'),

(6009, 1004, 0, '2026-01-14 16:07:00'),

(6010, 1004, 0, '2026-01-15 18:40:00'),

(6011, 1004, 0, '2026-01-16 10:25:00'),

(6012, 1006, 0, '2026-01-17 18:10:00'),

(6013, 1002, 0, '2026-01-18 14:50:00'),

(6014, 1003, 0, '2026-01-19 17:18:00'),

(6015, 1003, 0, '2026-01-20 15:32:00'),

(6016, 1006, 0, '2026-01-21 16:18:00'),

(6017, 1006, 0, '2026-01-22 13:08:00'),

(6018, 1003, 0, '2026-01-23 16:09:00'),

(6019, 1004, 0, '2026-01-24 13:03:00'),

(6020, 1002, 0, '2026-01-25 09:33:00'),

(6021, 1002, 0, '2026-01-26 09:05:00'),

(6022, 1004, 0, '2026-01-27 15:58:00'),

(6023, 1005, 0, '2026-01-28 17:32:00'),

(6024, 1002, 0, '2026-01-29 10:00:00'),

(6025, 1005, 0, '2026-01-30 12:03:00'),

(6026, 1005, 0, '2026-01-31 16:03:00'),

(6027, 1006, 0, '2026-02-01 18:39:00'),

(6028, 1006, 0, '2026-02-02 09:11:00'),

(6029, 1002, 0, '2026-02-03 17:36:00'),

(6030, 1006, 0, '2026-02-04 12:54:00'),

(6031, 1003, 0, '2026-02-05 10:31:00'),

(6032, 1002, 0, '2026-02-06 09:42:00'),

(6033, 1004, 0, '2026-02-07 13:03:00'),

(6034, 1005, 0, '2026-02-08 17:18:00'),

(6035, 1002, 0, '2026-02-09 10:10:00'),

(6036, 1004, 0, '2026-02-10 16:35:00'),

(6037, 1005, 0, '2026-02-11 16:13:00'),

(6038, 1002, 0, '2026-02-12 11:24:00'),

(6039, 1006, 0, '2026-02-13 13:31:00'),

(6040, 1006, 0, '2026-02-14 18:25:00'),

(6041, 1003, 0, '2026-02-15 11:45:00'),

(6042, 1006, 0, '2026-02-16 17:10:00'),

(6043, 1004, 0, '2026-02-17 15:48:00'),

(6044, 1005, 0, '2026-02-18 09:59:00'),

(6045, 1003, 0, '2026-02-19 18:58:00'),

(6046, 1005, 0, '2026-02-20 15:20:00'),

(6047, 1004, 0, '2026-02-21 11:39:00'),

(6048, 1005, 0, '2026-02-22 10:17:00'),

(6049, 1006, 0, '2026-02-23 10:52:00'),

(6050, 1006, 0, '2026-02-24 18:19:00'),

(6051, 1002, 0, '2026-02-25 11:16:00'),

(6052, 1006, 0, '2026-02-26 12:59:00'),

(6053, 1003, 0, '2026-02-27 11:42:00'),

(6054, 1002, 0, '2026-02-28 15:13:00'),

(6055, 1004, 0, '2026-03-01 15:37:00'),

(6056, 1005, 0, '2026-03-02 17:05:00'),

(6057, 1003, 0, '2026-03-03 10:13:00'),

(6058, 1002, 0, '2026-03-04 17:08:00'),

(6059, 1004, 0, '2026-03-05 13:20:00'),

(6060, 1006, 0, '2026-03-06 18:54:00'),

(6061, 1002, 0, '2026-03-07 13:55:00'),

(6062, 1003, 0, '2026-03-08 14:37:00'),

(6063, 1002, 0, '2026-03-09 10:35:00'),

(6064, 1002, 0, '2026-03-10 11:57:00'),

(6065, 1002, 0, '2026-03-11 09:59:00'),

(6066, 1002, 0, '2026-03-12 16:21:00'),

(6067, 1006, 0, '2026-03-13 18:26:00'),

(6068, 1003, 0, '2026-03-14 09:03:00'),

(6069, 1005, 0, '2026-03-15 14:00:00'),

(6070, 1003, 0, '2026-03-16 12:40:00'),

(6071, 1006, 0, '2026-03-17 16:11:00'),

(6072, 1004, 0, '2026-03-18 18:01:00'),

(6073, 1002, 0, '2026-03-19 10:35:00'),

(6074, 1002, 0, '2026-03-20 18:48:00'),

(6075, 1005, 0, '2026-03-21 12:09:00'),

(6076, 1002, 0, '2026-03-22 15:07:00'),

(6077, 1005, 0, '2026-03-23 17:54:00'),

(6078, 1005, 0, '2026-03-24 14:00:00'),

(6079, 1004, 0, '2026-03-25 12:45:00'),

(6080, 1005, 0, '2026-03-26 11:23:00'),

(6081, 1006, 0, '2026-03-27 11:46:00'),

(6082, 1006, 0, '2026-03-28 15:35:00'),

(6083, 1006, 0, '2026-03-29 16:52:00'),

(6084, 1005, 0, '2026-03-30 11:58:00'),

(6085, 1004, 0, '2026-03-31 12:35:00'),

(6086, 1006, 0, '2026-04-01 09:09:00'),

(6087, 1004, 0, '2026-04-02 10:59:00'),

(6088, 1002, 0, '2026-04-03 15:04:00'),

(6089, 1004, 0, '2026-04-04 16:39:00'),

(6090, 1002, 0, '2026-04-05 09:41:00'),

(6091, 1002, 0, '2026-04-06 12:18:00'),

(6092, 1004, 0, '2026-04-07 15:24:00'),

(6093, 1002, 0, '2026-04-08 18:34:00'),

(6094, 1003, 0, '2026-04-09 09:15:00'),

(6095, 1004, 0, '2026-04-10 17:45:00'),

(6096, 1005, 0, '2026-04-11 16:14:00'),

(6097, 1004, 0, '2026-04-12 15:25:00'),

(6098, 1006, 0, '2026-04-13 10:58:00'),

(6099, 1004, 0, '2026-04-14 11:53:00'),

(6100, 1005, 0, '2026-04-15 14:41:00'),

(6101, 1005, 0, '2026-04-16 11:10:00'),

(6102, 1006, 0, '2026-04-17 13:46:00'),

(6103, 1005, 0, '2026-04-18 09:23:00'),

(6104, 1002, 0, '2026-04-19 16:05:00'),

(6105, 1004, 0, '2026-04-20 09:08:00'),

(6106, 1003, 0, '2026-04-21 10:31:00'),

(6107, 1006, 0, '2026-04-22 14:21:00'),

(6108, 1006, 0, '2026-04-23 18:55:00'),

(6109, 1004, 0, '2026-04-24 09:31:00'),

(6110, 1002, 0, '2026-04-25 14:06:00'),

(6111, 1002, 0, '2026-04-26 13:00:00'),

(6112, 1006, 0, '2026-04-27 10:01:00'),

(6113, 1006, 0, '2026-04-28 11:28:00'),

(6114, 1006, 0, '2026-04-29 09:28:00'),

(6115, 1005, 0, '2026-04-30 10:01:00'),

(6116, 1002, 0, '2026-05-01 17:01:00'),

(6117, 1003, 0, '2026-05-02 16:55:00'),

(6118, 1005, 0, '2026-05-03 09:31:00'),

(6119, 1003, 0, '2026-05-04 16:51:00'),

(6120, 1006, 0, '2026-05-05 15:00:00'),

(6121, 1002, 0, '2026-05-06 15:36:00'),

(6122, 1003, 0, '2026-05-07 16:16:00'),

(6123, 1003, 0, '2026-05-08 16:56:00'),

(6124, 1003, 0, '2026-05-09 14:43:00');



INSERT INTO purchase_list_item

  (id, inventory_item_id, quantity, price_at_purchase, purchase_list_id, promotion_id, delivery_schedule_id, created_at)

VALUES

(8000, 7007, 3, 55.00, 6000, NULL, NULL, '2026-01-05 11:23:00'),

(8001, 7012, 3, 8500.00, 6000, NULL, NULL, '2026-01-05 12:42:01'),

(8002, 7004, 3, 60.00, 6000, 9001, NULL, '2026-01-05 10:38:02'),

(8003, 7011, 2, 180.00, 6000, NULL, NULL, '2026-01-05 17:46:03'),

(8004, 7021, 2, 52.00, 6000, NULL, NULL, '2026-01-05 11:29:04'),

(8005, 7000, 4, 40.00, 6000, 9000, NULL, '2026-01-05 13:59:05'),

(8006, 7000, 5, 40.00, 6000, 9000, NULL, '2026-01-05 12:43:06'),

(8007, 7009, 3, 480.00, 6000, NULL, NULL, '2026-01-05 09:14:07'),

(8008, 7004, 1, 60.00, 6000, 9001, NULL, '2026-01-05 14:25:08'),

(8009, 7017, 3, 115.00, 6000, NULL, NULL, '2026-01-05 10:13:09'),

(8010, 7001, 5, 30.00, 6000, 9000, NULL, '2026-01-05 14:13:10'),

(8011, 7029, 4, 12000.00, 6000, NULL, NULL, '2026-01-05 15:56:11'),

(8012, 7012, 4, 8500.00, 6000, NULL, NULL, '2026-01-05 11:16:12'),

(8013, 7015, 2, 28.00, 6000, NULL, NULL, '2026-01-05 12:47:13'),

(8014, 7032, 5, 58.00, 6000, NULL, NULL, '2026-01-05 17:16:14'),

(8015, 7015, 5, 28.00, 6000, NULL, NULL, '2026-01-05 15:57:15'),

(8016, 7022, 5, 260.00, 6000, NULL, NULL, '2026-01-05 15:23:16'),

(8017, 7000, 2, 40.00, 6000, 9000, NULL, '2026-01-05 11:32:17'),

(8018, 7027, 4, 3100.00, 6000, NULL, NULL, '2026-01-05 10:48:18'),

(8019, 7016, 1, 33.00, 6000, 9004, NULL, '2026-01-05 10:09:19'),

(8020, 7029, 2, 12000.00, 6000, NULL, NULL, '2026-01-05 15:38:20'),

(8021, 7018, 1, 58.00, 6000, NULL, NULL, '2026-01-05 15:24:21'),

(8022, 7001, 5, 30.00, 6000, 9000, NULL, '2026-01-05 16:33:22'),

(8023, 7011, 3, 180.00, 6000, NULL, NULL, '2026-01-05 17:55:23'),

(8024, 7017, 1, 115.00, 6000, NULL, NULL, '2026-01-05 10:43:24'),

(8025, 7028, 5, 52000.00, 6000, NULL, NULL, '2026-01-05 13:49:25'),

(8026, 7000, 1, 40.00, 6001, 9000, NULL, '2026-01-06 14:01:00'),

(8027, 7028, 5, 52000.00, 6001, NULL, NULL, '2026-01-06 17:14:01'),

(8028, 7000, 5, 40.00, 6001, 9000, NULL, '2026-01-06 12:00:02'),

(8029, 7001, 1, 30.00, 6001, 9000, NULL, '2026-01-06 09:14:03'),

(8030, 7015, 1, 28.00, 6001, NULL, NULL, '2026-01-06 09:55:04'),

(8031, 7031, 3, 90.00, 6001, NULL, NULL, '2026-01-06 10:32:05'),

(8032, 7020, 2, 105.00, 6001, NULL, NULL, '2026-01-06 13:42:06'),

(8033, 7019, 4, 88.00, 6001, NULL, NULL, '2026-01-06 12:34:07'),

(8034, 7004, 2, 60.00, 6001, 9001, NULL, '2026-01-06 18:36:08'),

(8035, 7030, 4, 125.00, 6001, NULL, NULL, '2026-01-06 12:50:09'),

(8036, 7034, 4, 45.00, 6001, NULL, NULL, '2026-01-06 15:12:10'),

(8037, 7010, 1, 420.00, 6001, NULL, NULL, '2026-01-06 10:42:11'),

(8038, 7015, 4, 28.00, 6001, NULL, NULL, '2026-01-06 14:27:12'),

(8039, 7008, 4, 250.00, 6001, NULL, NULL, '2026-01-06 16:55:13'),

(8040, 7016, 1, 33.00, 6001, 9004, NULL, '2026-01-06 10:03:14'),

(8041, 7009, 4, 480.00, 6001, NULL, NULL, '2026-01-06 14:51:15'),

(8042, 7033, 1, 270.00, 6001, NULL, NULL, '2026-01-06 12:12:16'),

(8043, 7023, 2, 470.00, 6001, NULL, NULL, '2026-01-06 17:28:17'),

(8044, 7024, 2, 415.00, 6001, 9015, NULL, '2026-01-06 15:11:18'),

(8045, 7021, 3, 52.00, 6001, NULL, NULL, '2026-01-06 16:15:19'),

(8046, 7033, 1, 270.00, 6001, NULL, NULL, '2026-01-06 16:51:20'),

(8047, 7035, 5, 185.00, 6001, NULL, NULL, '2026-01-06 10:03:21'),

(8048, 7011, 5, 180.00, 6001, NULL, NULL, '2026-01-06 09:05:22'),

(8049, 7026, 2, 8200.00, 6001, 9016, NULL, '2026-01-06 11:26:23'),

(8050, 7022, 4, 260.00, 6001, NULL, NULL, '2026-01-06 16:13:24'),

(8051, 7011, 4, 180.00, 6001, NULL, NULL, '2026-01-06 09:10:25'),

(8052, 7016, 4, 33.00, 6001, 9004, NULL, '2026-01-06 09:24:26'),

(8053, 7007, 3, 55.00, 6001, NULL, NULL, '2026-01-06 16:18:27'),

(8054, 7025, 5, 175.00, 6002, NULL, NULL, '2026-01-07 13:59:00'),

(8055, 7034, 1, 45.00, 6002, NULL, NULL, '2026-01-07 11:16:01'),

(8056, 7011, 1, 180.00, 6002, NULL, NULL, '2026-01-07 10:47:02'),

(8057, 7011, 5, 180.00, 6002, NULL, NULL, '2026-01-07 11:17:03'),

(8058, 7004, 3, 60.00, 6002, 9001, NULL, '2026-01-07 18:13:04'),

(8059, 7020, 3, 105.00, 6002, NULL, NULL, '2026-01-07 12:43:05'),

(8060, 7017, 3, 115.00, 6002, NULL, NULL, '2026-01-07 17:31:06'),

(8061, 7010, 3, 420.00, 6002, NULL, NULL, '2026-01-07 09:05:07'),

(8062, 7034, 4, 45.00, 6002, NULL, NULL, '2026-01-07 13:02:08'),

(8063, 7008, 1, 250.00, 6002, NULL, NULL, '2026-01-07 14:49:09'),

(8064, 7002, 2, 35.00, 6002, 9000, NULL, '2026-01-07 13:10:10'),

(8065, 7016, 4, 33.00, 6002, 9004, NULL, '2026-01-07 17:45:11'),

(8066, 7011, 4, 180.00, 6002, NULL, NULL, '2026-01-07 17:00:12'),

(8067, 7028, 1, 52000.00, 6002, NULL, NULL, '2026-01-07 10:56:13'),

(8068, 7020, 2, 105.00, 6002, NULL, NULL, '2026-01-07 17:02:14'),

(8069, 7000, 3, 40.00, 6002, 9000, NULL, '2026-01-07 18:35:15'),

(8070, 7010, 2, 420.00, 6002, NULL, NULL, '2026-01-07 15:08:16'),

(8071, 7004, 1, 60.00, 6002, 9001, NULL, '2026-01-07 13:23:17'),

(8072, 7032, 1, 58.00, 6002, NULL, NULL, '2026-01-07 14:13:18'),

(8073, 7022, 2, 260.00, 6002, NULL, NULL, '2026-01-07 10:22:19'),

(8074, 7001, 5, 30.00, 6002, 9000, NULL, '2026-01-07 15:39:20'),

(8075, 7026, 2, 8200.00, 6002, 9016, NULL, '2026-01-07 12:55:21'),

(8076, 7009, 2, 480.00, 6002, NULL, NULL, '2026-01-07 11:56:22'),

(8077, 7022, 4, 260.00, 6002, NULL, NULL, '2026-01-07 09:11:23'),

(8078, 7031, 3, 90.00, 6002, NULL, NULL, '2026-01-07 15:51:24'),

(8079, 7022, 2, 260.00, 6002, NULL, NULL, '2026-01-07 13:10:25'),

(8080, 7023, 1, 470.00, 6002, NULL, NULL, '2026-01-07 15:55:26'),

(8081, 7004, 1, 60.00, 6002, 9001, NULL, '2026-01-07 16:14:27'),

(8082, 7007, 2, 55.00, 6002, NULL, NULL, '2026-01-07 16:22:28'),

(8083, 7022, 3, 260.00, 6003, NULL, NULL, '2026-01-08 15:44:00'),

(8084, 7016, 3, 33.00, 6003, 9004, NULL, '2026-01-08 17:08:01'),

(8085, 7000, 2, 40.00, 6003, 9000, NULL, '2026-01-08 15:42:02'),

(8086, 7014, 4, 42.00, 6003, NULL, NULL, '2026-01-08 11:39:03'),

(8087, 7024, 5, 415.00, 6003, 9015, NULL, '2026-01-08 13:25:04'),

(8088, 7002, 5, 35.00, 6003, 9000, NULL, '2026-01-08 09:19:05'),

(8089, 7018, 3, 58.00, 6003, NULL, NULL, '2026-01-08 12:27:06'),

(8090, 7012, 5, 8500.00, 6003, NULL, NULL, '2026-01-08 18:41:07'),

(8091, 7032, 3, 58.00, 6003, NULL, NULL, '2026-01-08 16:28:08'),

(8092, 7014, 4, 42.00, 6003, NULL, NULL, '2026-01-08 12:32:09'),

(8093, 7035, 4, 185.00, 6003, NULL, NULL, '2026-01-08 11:42:10'),

(8094, 7005, 1, 85.00, 6003, NULL, NULL, '2026-01-08 13:32:11'),

(8095, 7008, 5, 250.00, 6003, NULL, NULL, '2026-01-08 14:05:12'),

(8096, 7006, 2, 110.00, 6003, NULL, NULL, '2026-01-08 13:14:13'),

(8097, 7002, 2, 35.00, 6003, 9000, NULL, '2026-01-08 11:01:14'),

(8098, 7035, 1, 185.00, 6003, NULL, NULL, '2026-01-08 12:30:15'),

(8099, 7016, 5, 33.00, 6003, 9004, NULL, '2026-01-08 10:29:16'),

(8100, 7022, 4, 260.00, 6003, NULL, NULL, '2026-01-08 18:12:17'),

(8101, 7003, 4, 120.00, 6003, 9001, NULL, '2026-01-08 16:25:18'),

(8102, 7031, 2, 90.00, 6003, NULL, NULL, '2026-01-08 11:41:19'),

(8103, 7004, 1, 60.00, 6003, 9001, NULL, '2026-01-08 10:49:20'),

(8104, 7030, 4, 125.00, 6003, NULL, NULL, '2026-01-08 12:11:21'),

(8105, 7012, 4, 8500.00, 6004, NULL, NULL, '2026-01-09 12:17:00'),

(8106, 7032, 4, 58.00, 6004, NULL, NULL, '2026-01-09 16:01:01'),

(8107, 7019, 4, 88.00, 6004, NULL, NULL, '2026-01-09 14:42:02'),

(8108, 7024, 4, 415.00, 6004, 9015, NULL, '2026-01-09 11:53:03'),

(8109, 7026, 4, 8200.00, 6004, 9016, NULL, '2026-01-09 11:39:04'),

(8110, 7012, 5, 8500.00, 6004, NULL, NULL, '2026-01-09 09:58:05'),

(8111, 7029, 4, 12000.00, 6004, NULL, NULL, '2026-01-09 18:36:06'),

(8112, 7008, 1, 250.00, 6004, NULL, NULL, '2026-01-09 10:41:07'),

(8113, 7021, 4, 52.00, 6004, NULL, NULL, '2026-01-09 11:55:08'),

(8114, 7020, 4, 105.00, 6004, NULL, NULL, '2026-01-09 11:03:09'),

(8115, 7001, 3, 30.00, 6004, 9000, NULL, '2026-01-09 15:20:10'),

(8116, 7023, 2, 470.00, 6004, NULL, NULL, '2026-01-09 16:20:11'),

(8117, 7011, 3, 180.00, 6004, NULL, NULL, '2026-01-09 15:17:12'),

(8118, 7028, 4, 52000.00, 6004, NULL, NULL, '2026-01-09 13:53:13'),

(8119, 7023, 1, 470.00, 6004, NULL, NULL, '2026-01-09 16:01:14'),

(8120, 7007, 5, 55.00, 6004, NULL, NULL, '2026-01-09 09:22:15'),

(8121, 7024, 2, 415.00, 6004, 9015, NULL, '2026-01-09 10:49:16'),

(8122, 7020, 1, 105.00, 6004, NULL, NULL, '2026-01-09 09:15:17'),

(8123, 7033, 2, 270.00, 6004, NULL, NULL, '2026-01-09 09:39:18'),

(8124, 7012, 2, 8500.00, 6004, NULL, NULL, '2026-01-09 12:08:19'),

(8125, 7028, 4, 52000.00, 6004, NULL, NULL, '2026-01-09 10:36:20'),

(8126, 7013, 2, 3200.00, 6004, NULL, NULL, '2026-01-09 16:44:21'),

(8127, 7021, 3, 52.00, 6004, NULL, NULL, '2026-01-09 14:10:22'),

(8128, 7003, 5, 120.00, 6004, 9001, NULL, '2026-01-09 18:47:23'),

(8129, 7004, 1, 60.00, 6004, 9001, NULL, '2026-01-09 11:19:24'),

(8130, 7013, 1, 3200.00, 6004, NULL, NULL, '2026-01-09 18:01:25'),

(8131, 7016, 3, 33.00, 6004, 9004, NULL, '2026-01-09 18:43:26'),

(8132, 7023, 4, 470.00, 6004, NULL, NULL, '2026-01-09 15:45:27'),

(8133, 7031, 2, 90.00, 6004, NULL, NULL, '2026-01-09 10:37:28'),

(8134, 7026, 2, 8200.00, 6004, 9016, NULL, '2026-01-09 10:44:29'),

(8135, 7025, 3, 175.00, 6005, NULL, NULL, '2026-01-10 14:17:00'),

(8136, 7016, 5, 33.00, 6005, 9004, NULL, '2026-01-10 13:35:01'),

(8137, 7018, 1, 58.00, 6005, NULL, NULL, '2026-01-10 17:12:02'),

(8138, 7015, 1, 28.00, 6005, NULL, NULL, '2026-01-10 12:46:03'),

(8139, 7004, 4, 60.00, 6005, 9001, NULL, '2026-01-10 16:35:04'),

(8140, 7031, 2, 90.00, 6005, NULL, NULL, '2026-01-10 16:41:05'),

(8141, 7004, 4, 60.00, 6005, 9001, NULL, '2026-01-10 16:50:06'),

(8142, 7024, 1, 415.00, 6005, 9015, NULL, '2026-01-10 10:18:07'),

(8143, 7000, 2, 40.00, 6005, 9000, NULL, '2026-01-10 15:44:08'),

(8144, 7016, 2, 33.00, 6005, 9004, NULL, '2026-01-10 13:42:09'),

(8145, 7029, 5, 12000.00, 6005, NULL, NULL, '2026-01-10 14:30:10'),

(8146, 7020, 5, 105.00, 6005, NULL, NULL, '2026-01-10 17:22:11'),

(8147, 7019, 4, 88.00, 6005, NULL, NULL, '2026-01-10 17:21:12'),

(8148, 7009, 3, 480.00, 6005, NULL, NULL, '2026-01-10 16:17:13'),

(8149, 7032, 3, 58.00, 6005, NULL, NULL, '2026-01-10 13:14:14'),

(8150, 7033, 1, 270.00, 6005, NULL, NULL, '2026-01-10 12:20:15'),

(8151, 7009, 1, 480.00, 6005, NULL, NULL, '2026-01-10 17:48:16'),

(8152, 7019, 2, 88.00, 6005, NULL, NULL, '2026-01-10 12:13:17'),

(8153, 7000, 4, 40.00, 6005, 9000, NULL, '2026-01-10 13:46:18'),

(8154, 7000, 5, 40.00, 6005, 9000, NULL, '2026-01-10 17:38:19'),

(8155, 7018, 3, 58.00, 6005, NULL, NULL, '2026-01-10 10:53:20'),

(8156, 7017, 2, 115.00, 6005, NULL, NULL, '2026-01-10 13:14:21'),

(8157, 7023, 3, 470.00, 6005, NULL, NULL, '2026-01-10 11:19:22'),

(8158, 7012, 4, 8500.00, 6006, NULL, NULL, '2026-01-11 16:44:00'),

(8159, 7002, 5, 35.00, 6006, 9000, NULL, '2026-01-11 16:18:01'),

(8160, 7021, 1, 52.00, 6006, NULL, NULL, '2026-01-11 12:18:02'),

(8161, 7000, 3, 40.00, 6006, 9000, NULL, '2026-01-11 16:04:03'),

(8162, 7024, 2, 415.00, 6006, 9015, NULL, '2026-01-11 13:50:04'),

(8163, 7000, 5, 40.00, 6006, 9000, NULL, '2026-01-11 12:27:05'),

(8164, 7011, 1, 180.00, 6006, NULL, NULL, '2026-01-11 17:14:06'),

(8165, 7034, 2, 45.00, 6006, NULL, NULL, '2026-01-11 13:52:07'),

(8166, 7016, 2, 33.00, 6006, 9004, NULL, '2026-01-11 10:03:08'),

(8167, 7022, 2, 260.00, 6006, NULL, NULL, '2026-01-11 13:38:09'),

(8168, 7014, 5, 42.00, 6006, NULL, NULL, '2026-01-11 13:28:10'),

(8169, 7026, 1, 8200.00, 6006, 9016, NULL, '2026-01-11 16:44:11'),

(8170, 7006, 3, 110.00, 6006, NULL, NULL, '2026-01-11 15:17:12'),

(8171, 7035, 5, 185.00, 6006, NULL, NULL, '2026-01-11 17:31:13'),

(8172, 7007, 4, 55.00, 6006, NULL, NULL, '2026-01-11 10:38:14'),

(8173, 7000, 1, 40.00, 6006, 9000, NULL, '2026-01-11 15:47:15'),

(8174, 7027, 3, 3100.00, 6006, NULL, NULL, '2026-01-11 18:16:16'),

(8175, 7032, 1, 58.00, 6006, NULL, NULL, '2026-01-11 10:14:17'),

(8176, 7019, 5, 88.00, 6006, NULL, NULL, '2026-01-11 18:01:18'),

(8177, 7030, 3, 125.00, 6006, NULL, NULL, '2026-01-11 18:02:19'),

(8178, 7008, 2, 250.00, 6006, NULL, NULL, '2026-01-11 16:33:20'),

(8179, 7012, 4, 8500.00, 6006, NULL, NULL, '2026-01-11 13:11:21'),

(8180, 7019, 5, 88.00, 6006, NULL, NULL, '2026-01-11 15:40:22'),

(8181, 7000, 4, 40.00, 6006, 9000, NULL, '2026-01-11 10:30:23'),

(8182, 7017, 3, 115.00, 6006, NULL, NULL, '2026-01-11 15:21:24'),

(8183, 7009, 3, 480.00, 6006, NULL, NULL, '2026-01-11 10:54:25'),

(8184, 7023, 4, 470.00, 6007, NULL, NULL, '2026-01-12 14:59:00'),

(8185, 7033, 5, 270.00, 6007, NULL, NULL, '2026-01-12 13:52:01'),

(8186, 7011, 1, 180.00, 6007, NULL, NULL, '2026-01-12 13:46:02'),

(8187, 7002, 3, 35.00, 6007, 9000, NULL, '2026-01-12 18:37:03'),

(8188, 7010, 4, 420.00, 6007, NULL, NULL, '2026-01-12 11:28:04'),

(8189, 7026, 5, 8200.00, 6007, 9016, NULL, '2026-01-12 16:22:05'),

(8190, 7035, 3, 185.00, 6007, NULL, NULL, '2026-01-12 17:48:06'),

(8191, 7008, 5, 250.00, 6007, NULL, NULL, '2026-01-12 15:29:07'),

(8192, 7029, 3, 12000.00, 6007, NULL, NULL, '2026-01-12 12:44:08'),

(8193, 7025, 2, 175.00, 6007, NULL, NULL, '2026-01-12 18:24:09'),

(8194, 7021, 2, 52.00, 6007, NULL, NULL, '2026-01-12 15:02:10'),

(8195, 7021, 3, 52.00, 6007, NULL, NULL, '2026-01-12 16:45:11'),

(8196, 7027, 4, 3100.00, 6007, NULL, NULL, '2026-01-12 15:42:12'),

(8197, 7035, 2, 185.00, 6007, NULL, NULL, '2026-01-12 16:02:13'),

(8198, 7002, 2, 35.00, 6007, 9000, NULL, '2026-01-12 17:37:14'),

(8199, 7017, 3, 115.00, 6007, NULL, NULL, '2026-01-12 10:55:15'),

(8200, 7029, 4, 12000.00, 6007, NULL, NULL, '2026-01-12 10:33:16'),

(8201, 7020, 4, 105.00, 6007, NULL, NULL, '2026-01-12 09:46:17'),

(8202, 7015, 2, 28.00, 6007, NULL, NULL, '2026-01-12 15:55:18'),

(8203, 7003, 2, 120.00, 6007, 9001, NULL, '2026-01-12 10:30:19'),

(8204, 7018, 3, 58.00, 6007, NULL, NULL, '2026-01-12 14:39:20'),

(8205, 7010, 4, 420.00, 6007, NULL, NULL, '2026-01-12 10:54:21'),

(8206, 7004, 3, 60.00, 6007, 9001, NULL, '2026-01-12 17:24:22'),

(8207, 7026, 3, 8200.00, 6007, 9016, NULL, '2026-01-12 16:55:23'),

(8208, 7024, 5, 415.00, 6007, 9015, NULL, '2026-01-12 09:39:24'),

(8209, 7017, 1, 115.00, 6007, NULL, NULL, '2026-01-12 12:40:25'),

(8210, 7009, 3, 480.00, 6007, NULL, NULL, '2026-01-12 12:47:26'),

(8211, 7002, 1, 35.00, 6007, 9000, NULL, '2026-01-12 15:06:27'),

(8212, 7023, 1, 470.00, 6007, NULL, NULL, '2026-01-12 16:10:28'),

(8213, 7002, 5, 35.00, 6008, 9000, NULL, '2026-01-13 14:14:00'),

(8214, 7023, 2, 470.00, 6008, NULL, NULL, '2026-01-13 18:16:01'),

(8215, 7002, 2, 35.00, 6008, 9000, NULL, '2026-01-13 10:57:02'),

(8216, 7005, 1, 85.00, 6008, NULL, NULL, '2026-01-13 13:50:03'),

(8217, 7014, 4, 42.00, 6008, NULL, NULL, '2026-01-13 09:37:04'),

(8218, 7012, 3, 8500.00, 6008, NULL, NULL, '2026-01-13 11:05:05'),

(8219, 7030, 3, 125.00, 6008, NULL, NULL, '2026-01-13 14:47:06'),

(8220, 7023, 4, 470.00, 6008, NULL, NULL, '2026-01-13 11:12:07'),

(8221, 7025, 2, 175.00, 6008, NULL, NULL, '2026-01-13 17:56:08'),

(8222, 7024, 3, 415.00, 6008, 9015, NULL, '2026-01-13 17:32:09'),

(8223, 7011, 3, 180.00, 6008, NULL, NULL, '2026-01-13 11:16:10'),

(8224, 7004, 4, 60.00, 6008, 9001, NULL, '2026-01-13 13:47:11'),

(8225, 7022, 3, 260.00, 6008, NULL, NULL, '2026-01-13 10:29:12'),

(8226, 7004, 1, 60.00, 6008, 9001, NULL, '2026-01-13 11:48:13'),

(8227, 7009, 2, 480.00, 6008, NULL, NULL, '2026-01-13 15:54:14'),

(8228, 7033, 5, 270.00, 6008, NULL, NULL, '2026-01-13 14:05:15'),

(8229, 7001, 4, 30.00, 6008, 9000, NULL, '2026-01-13 09:16:16'),

(8230, 7001, 5, 30.00, 6008, 9000, NULL, '2026-01-13 10:29:17'),

(8231, 7012, 3, 8500.00, 6008, NULL, NULL, '2026-01-13 13:37:18'),

(8232, 7033, 4, 270.00, 6008, NULL, NULL, '2026-01-13 14:06:19'),

(8233, 7024, 2, 415.00, 6008, 9015, NULL, '2026-01-13 16:01:20'),

(8234, 7032, 5, 58.00, 6008, NULL, NULL, '2026-01-13 17:20:21'),

(8235, 7018, 5, 58.00, 6008, NULL, NULL, '2026-01-13 12:41:22'),

(8236, 7007, 1, 55.00, 6008, NULL, NULL, '2026-01-13 16:58:23'),

(8237, 7018, 3, 58.00, 6008, NULL, NULL, '2026-01-13 15:07:24'),

(8238, 7009, 2, 480.00, 6008, NULL, NULL, '2026-01-13 09:02:25'),

(8239, 7015, 1, 28.00, 6009, NULL, NULL, '2026-01-14 17:13:00'),

(8240, 7004, 5, 60.00, 6009, 9001, NULL, '2026-01-14 12:52:01'),

(8241, 7016, 2, 33.00, 6009, 9004, NULL, '2026-01-14 14:49:02'),

(8242, 7026, 2, 8200.00, 6009, 9016, NULL, '2026-01-14 18:00:03'),

(8243, 7027, 3, 3100.00, 6009, NULL, NULL, '2026-01-14 11:08:04'),

(8244, 7003, 5, 120.00, 6009, 9001, NULL, '2026-01-14 13:51:05'),

(8245, 7018, 2, 58.00, 6009, NULL, NULL, '2026-01-14 10:42:06'),

(8246, 7011, 1, 180.00, 6009, NULL, NULL, '2026-01-14 11:00:07'),

(8247, 7001, 3, 30.00, 6009, 9000, NULL, '2026-01-14 12:37:08'),

(8248, 7032, 3, 58.00, 6009, NULL, NULL, '2026-01-14 09:11:09'),

(8249, 7015, 3, 28.00, 6009, NULL, NULL, '2026-01-14 09:08:10'),

(8250, 7034, 4, 45.00, 6009, NULL, NULL, '2026-01-14 17:07:11'),

(8251, 7011, 1, 180.00, 6009, NULL, NULL, '2026-01-14 16:28:12'),

(8252, 7025, 3, 175.00, 6009, NULL, NULL, '2026-01-14 17:37:13'),

(8253, 7033, 1, 270.00, 6009, NULL, NULL, '2026-01-14 16:32:14'),

(8254, 7012, 2, 8500.00, 6009, NULL, NULL, '2026-01-14 18:02:15'),

(8255, 7002, 5, 35.00, 6009, 9000, NULL, '2026-01-14 13:29:16'),

(8256, 7004, 1, 60.00, 6009, 9001, NULL, '2026-01-14 09:30:17'),

(8257, 7028, 4, 52000.00, 6009, NULL, NULL, '2026-01-14 15:43:18'),

(8258, 7023, 1, 470.00, 6009, NULL, NULL, '2026-01-14 16:45:19'),

(8259, 7004, 4, 60.00, 6009, 9001, NULL, '2026-01-14 10:57:20'),

(8260, 7031, 1, 90.00, 6009, NULL, NULL, '2026-01-14 14:38:21'),

(8261, 7035, 2, 185.00, 6009, NULL, NULL, '2026-01-14 10:08:22'),

(8262, 7004, 4, 60.00, 6010, 9001, NULL, '2026-01-15 17:49:00'),

(8263, 7011, 5, 180.00, 6010, NULL, NULL, '2026-01-15 18:43:01'),

(8264, 7017, 5, 115.00, 6010, NULL, NULL, '2026-01-15 09:38:02'),

(8265, 7004, 3, 60.00, 6010, 9001, NULL, '2026-01-15 09:11:03'),

(8266, 7000, 3, 40.00, 6010, 9000, NULL, '2026-01-15 13:58:04'),

(8267, 7003, 3, 120.00, 6010, 9001, NULL, '2026-01-15 14:00:05'),

(8268, 7006, 2, 110.00, 6010, NULL, NULL, '2026-01-15 11:36:06'),

(8269, 7011, 4, 180.00, 6010, NULL, NULL, '2026-01-15 10:09:07'),

(8270, 7014, 1, 42.00, 6010, NULL, NULL, '2026-01-15 10:47:08'),

(8271, 7016, 5, 33.00, 6010, 9004, NULL, '2026-01-15 12:24:09'),

(8272, 7026, 4, 8200.00, 6010, 9016, NULL, '2026-01-15 16:21:10'),

(8273, 7009, 2, 480.00, 6010, NULL, NULL, '2026-01-15 14:19:11'),

(8274, 7031, 3, 90.00, 6010, NULL, NULL, '2026-01-15 18:38:12'),

(8275, 7018, 1, 58.00, 6010, NULL, NULL, '2026-01-15 09:09:13'),

(8276, 7007, 2, 55.00, 6010, NULL, NULL, '2026-01-15 18:03:14'),

(8277, 7025, 1, 175.00, 6010, NULL, NULL, '2026-01-15 13:28:15'),

(8278, 7031, 4, 90.00, 6010, NULL, NULL, '2026-01-15 16:38:16'),

(8279, 7025, 4, 175.00, 6010, NULL, NULL, '2026-01-15 15:17:17'),

(8280, 7028, 2, 52000.00, 6010, NULL, NULL, '2026-01-15 17:07:18'),

(8281, 7033, 3, 270.00, 6010, NULL, NULL, '2026-01-15 15:07:19'),

(8282, 7028, 3, 52000.00, 6010, NULL, NULL, '2026-01-15 18:31:20'),

(8283, 7018, 5, 58.00, 6010, NULL, NULL, '2026-01-15 13:02:21'),

(8284, 7004, 2, 60.00, 6010, 9001, NULL, '2026-01-15 15:38:22'),

(8285, 7015, 1, 28.00, 6010, NULL, NULL, '2026-01-15 09:13:23'),

(8286, 7029, 3, 12000.00, 6010, NULL, NULL, '2026-01-15 12:49:24'),

(8287, 7007, 2, 55.00, 6010, NULL, NULL, '2026-01-15 13:18:25'),

(8288, 7030, 3, 125.00, 6010, NULL, NULL, '2026-01-15 10:00:26'),

(8289, 7007, 4, 55.00, 6010, NULL, NULL, '2026-01-15 15:11:27'),

(8290, 7002, 2, 35.00, 6010, 9000, NULL, '2026-01-15 15:34:28'),

(8291, 7017, 2, 115.00, 6010, NULL, NULL, '2026-01-15 17:35:29'),

(8292, 7017, 1, 115.00, 6011, NULL, NULL, '2026-01-16 11:49:00'),

(8293, 7003, 4, 120.00, 6011, 9001, NULL, '2026-01-16 16:48:01'),

(8294, 7034, 5, 45.00, 6011, NULL, NULL, '2026-01-16 18:28:02'),

(8295, 7003, 5, 120.00, 6011, 9001, NULL, '2026-01-16 18:20:03'),

(8296, 7018, 3, 58.00, 6011, NULL, NULL, '2026-01-16 11:28:04'),

(8297, 7035, 1, 185.00, 6011, NULL, NULL, '2026-01-16 16:28:05'),

(8298, 7028, 3, 52000.00, 6011, NULL, NULL, '2026-01-16 13:37:06'),

(8299, 7003, 1, 120.00, 6011, 9001, NULL, '2026-01-16 14:32:07'),

(8300, 7018, 1, 58.00, 6011, NULL, NULL, '2026-01-16 13:29:08'),

(8301, 7017, 4, 115.00, 6011, NULL, NULL, '2026-01-16 09:03:09'),

(8302, 7032, 3, 58.00, 6011, NULL, NULL, '2026-01-16 13:04:10'),

(8303, 7027, 1, 3100.00, 6011, NULL, NULL, '2026-01-16 18:38:11'),

(8304, 7007, 5, 55.00, 6011, NULL, NULL, '2026-01-16 15:29:12'),

(8305, 7018, 5, 58.00, 6011, NULL, NULL, '2026-01-16 17:50:13'),

(8306, 7015, 1, 28.00, 6011, NULL, NULL, '2026-01-16 16:58:14'),

(8307, 7016, 5, 33.00, 6011, 9004, NULL, '2026-01-16 12:20:15'),

(8308, 7002, 5, 35.00, 6011, 9000, NULL, '2026-01-16 16:32:16'),

(8309, 7007, 2, 55.00, 6011, NULL, NULL, '2026-01-16 09:28:17'),

(8310, 7000, 1, 40.00, 6011, 9000, NULL, '2026-01-16 14:45:18'),

(8311, 7003, 1, 120.00, 6011, 9001, NULL, '2026-01-16 17:41:19'),

(8312, 7009, 2, 480.00, 6011, NULL, NULL, '2026-01-16 09:15:20'),

(8313, 7002, 4, 35.00, 6011, 9000, NULL, '2026-01-16 16:33:21'),

(8314, 7016, 3, 33.00, 6012, 9004, NULL, '2026-01-17 18:08:00'),

(8315, 7007, 5, 55.00, 6012, NULL, NULL, '2026-01-17 15:09:01'),

(8316, 7032, 2, 58.00, 6012, NULL, NULL, '2026-01-17 11:53:02'),

(8317, 7014, 5, 42.00, 6012, NULL, NULL, '2026-01-17 11:46:03'),

(8318, 7012, 4, 8500.00, 6012, NULL, NULL, '2026-01-17 09:26:04'),

(8319, 7014, 3, 42.00, 6012, NULL, NULL, '2026-01-17 12:28:05'),

(8320, 7002, 5, 35.00, 6012, 9000, NULL, '2026-01-17 13:48:06'),

(8321, 7035, 4, 185.00, 6012, NULL, NULL, '2026-01-17 12:34:07'),

(8322, 7025, 2, 175.00, 6012, NULL, NULL, '2026-01-17 13:51:08'),

(8323, 7025, 4, 175.00, 6012, NULL, NULL, '2026-01-17 12:23:09'),

(8324, 7000, 5, 40.00, 6012, 9000, NULL, '2026-01-17 16:29:10'),

(8325, 7024, 3, 415.00, 6012, 9015, NULL, '2026-01-17 15:32:11'),

(8326, 7002, 5, 35.00, 6012, 9000, NULL, '2026-01-17 15:10:12'),

(8327, 7027, 2, 3100.00, 6012, NULL, NULL, '2026-01-17 18:08:13'),

(8328, 7015, 3, 28.00, 6012, NULL, NULL, '2026-01-17 09:41:14'),

(8329, 7008, 4, 250.00, 6012, NULL, NULL, '2026-01-17 14:35:15'),

(8330, 7002, 1, 35.00, 6012, 9000, NULL, '2026-01-17 17:54:16'),

(8331, 7028, 1, 52000.00, 6012, NULL, NULL, '2026-01-17 13:05:17'),

(8332, 7034, 2, 45.00, 6012, NULL, NULL, '2026-01-17 13:28:18'),

(8333, 7033, 5, 270.00, 6012, NULL, NULL, '2026-01-17 11:53:19'),

(8334, 7003, 4, 120.00, 6012, 9001, NULL, '2026-01-17 10:58:20'),

(8335, 7022, 2, 260.00, 6012, NULL, NULL, '2026-01-17 16:56:21'),

(8336, 7013, 3, 3200.00, 6012, NULL, NULL, '2026-01-17 09:26:22'),

(8337, 7022, 1, 260.00, 6012, NULL, NULL, '2026-01-17 15:32:23'),

(8338, 7015, 3, 28.00, 6012, NULL, NULL, '2026-01-17 12:24:24'),

(8339, 7004, 1, 60.00, 6012, 9001, NULL, '2026-01-17 14:14:25'),

(8340, 7030, 1, 125.00, 6012, NULL, NULL, '2026-01-17 14:59:26'),

(8341, 7028, 1, 52000.00, 6013, NULL, NULL, '2026-01-18 15:23:00'),

(8342, 7021, 3, 52.00, 6013, NULL, NULL, '2026-01-18 09:22:01'),

(8343, 7007, 1, 55.00, 6013, NULL, NULL, '2026-01-18 14:15:02'),

(8344, 7031, 1, 90.00, 6013, NULL, NULL, '2026-01-18 18:47:03'),

(8345, 7030, 3, 125.00, 6013, NULL, NULL, '2026-01-18 11:02:04'),

(8346, 7033, 3, 270.00, 6013, NULL, NULL, '2026-01-18 17:21:05'),

(8347, 7013, 2, 3200.00, 6013, NULL, NULL, '2026-01-18 16:44:06'),

(8348, 7008, 4, 250.00, 6013, NULL, NULL, '2026-01-18 11:51:07'),

(8349, 7002, 2, 35.00, 6013, 9000, NULL, '2026-01-18 10:45:08'),

(8350, 7024, 4, 415.00, 6013, 9015, NULL, '2026-01-18 09:18:09'),

(8351, 7003, 2, 120.00, 6013, 9001, NULL, '2026-01-18 09:50:10'),

(8352, 7008, 2, 250.00, 6013, NULL, NULL, '2026-01-18 09:20:11'),

(8353, 7016, 3, 33.00, 6013, 9004, NULL, '2026-01-18 17:25:12'),

(8354, 7016, 5, 33.00, 6013, 9004, NULL, '2026-01-18 16:16:13'),

(8355, 7006, 1, 110.00, 6013, NULL, NULL, '2026-01-18 12:18:14'),

(8356, 7022, 3, 260.00, 6013, NULL, NULL, '2026-01-18 09:55:15'),

(8357, 7020, 3, 105.00, 6013, NULL, NULL, '2026-01-18 13:07:16'),

(8358, 7012, 3, 8500.00, 6013, NULL, NULL, '2026-01-18 15:56:17'),

(8359, 7001, 4, 30.00, 6013, 9000, NULL, '2026-01-18 16:57:18'),

(8360, 7000, 4, 40.00, 6013, 9000, NULL, '2026-01-18 14:11:19'),

(8361, 7017, 4, 115.00, 6013, NULL, NULL, '2026-01-18 16:23:20'),

(8362, 7013, 5, 3200.00, 6013, NULL, NULL, '2026-01-18 13:51:21'),

(8363, 7018, 1, 58.00, 6013, NULL, NULL, '2026-01-18 15:05:22'),

(8364, 7001, 4, 30.00, 6013, 9000, NULL, '2026-01-18 18:52:23'),

(8365, 7003, 2, 120.00, 6014, 9001, NULL, '2026-01-19 16:33:00'),

(8366, 7031, 4, 90.00, 6014, NULL, NULL, '2026-01-19 17:07:01'),

(8367, 7000, 3, 40.00, 6014, 9000, NULL, '2026-01-19 13:45:02'),

(8368, 7030, 4, 125.00, 6014, NULL, NULL, '2026-01-19 12:39:03'),

(8369, 7020, 3, 105.00, 6014, NULL, NULL, '2026-01-19 16:12:04'),

(8370, 7025, 1, 175.00, 6014, NULL, NULL, '2026-01-19 11:54:05'),

(8371, 7023, 1, 470.00, 6014, NULL, NULL, '2026-01-19 16:11:06'),

(8372, 7003, 4, 120.00, 6014, 9001, NULL, '2026-01-19 10:51:07'),

(8373, 7001, 3, 30.00, 6014, 9000, NULL, '2026-01-19 14:45:08'),

(8374, 7028, 1, 52000.00, 6014, NULL, NULL, '2026-01-19 17:34:09'),

(8375, 7002, 3, 35.00, 6014, 9000, NULL, '2026-01-19 13:54:10'),

(8376, 7033, 2, 270.00, 6014, NULL, NULL, '2026-01-19 11:50:11'),

(8377, 7011, 3, 180.00, 6014, NULL, NULL, '2026-01-19 17:14:12'),

(8378, 7025, 1, 175.00, 6014, NULL, NULL, '2026-01-19 12:50:13'),

(8379, 7003, 2, 120.00, 6014, 9001, NULL, '2026-01-19 12:50:14'),

(8380, 7017, 4, 115.00, 6014, NULL, NULL, '2026-01-19 09:23:15'),

(8381, 7018, 5, 58.00, 6014, NULL, NULL, '2026-01-19 18:23:16'),

(8382, 7006, 4, 110.00, 6014, NULL, NULL, '2026-01-19 17:08:17'),

(8383, 7016, 5, 33.00, 6014, 9004, NULL, '2026-01-19 10:04:18'),

(8384, 7009, 3, 480.00, 6014, NULL, NULL, '2026-01-19 15:45:19'),

(8385, 7002, 4, 35.00, 6014, 9000, NULL, '2026-01-19 17:26:20'),

(8386, 7028, 4, 52000.00, 6014, NULL, NULL, '2026-01-19 18:04:21'),

(8387, 7023, 2, 470.00, 6014, NULL, NULL, '2026-01-19 14:41:22'),

(8388, 7008, 1, 250.00, 6014, NULL, NULL, '2026-01-19 16:29:23'),

(8389, 7018, 5, 58.00, 6014, NULL, NULL, '2026-01-19 14:08:24'),

(8390, 7005, 5, 85.00, 6014, NULL, NULL, '2026-01-19 18:11:25'),

(8391, 7023, 4, 470.00, 6015, NULL, NULL, '2026-01-20 13:29:00'),

(8392, 7007, 1, 55.00, 6015, NULL, NULL, '2026-01-20 09:10:01'),

(8393, 7023, 4, 470.00, 6015, NULL, NULL, '2026-01-20 15:30:02'),

(8394, 7023, 4, 470.00, 6015, NULL, NULL, '2026-01-20 12:21:03'),

(8395, 7022, 5, 260.00, 6015, NULL, NULL, '2026-01-20 11:20:04'),

(8396, 7026, 3, 8200.00, 6015, 9016, NULL, '2026-01-20 14:25:05'),

(8397, 7001, 2, 30.00, 6015, 9000, NULL, '2026-01-20 14:32:06'),

(8398, 7004, 5, 60.00, 6015, 9001, NULL, '2026-01-20 10:20:07'),

(8399, 7023, 2, 470.00, 6015, NULL, NULL, '2026-01-20 16:07:08'),

(8400, 7034, 3, 45.00, 6015, NULL, NULL, '2026-01-20 16:15:09'),

(8401, 7026, 2, 8200.00, 6015, 9016, NULL, '2026-01-20 10:03:10'),

(8402, 7007, 3, 55.00, 6015, NULL, NULL, '2026-01-20 15:55:11'),

(8403, 7012, 5, 8500.00, 6015, NULL, NULL, '2026-01-20 15:15:12'),

(8404, 7001, 2, 30.00, 6015, 9000, NULL, '2026-01-20 14:59:13'),

(8405, 7033, 5, 270.00, 6015, NULL, NULL, '2026-01-20 14:12:14'),

(8406, 7012, 2, 8500.00, 6015, NULL, NULL, '2026-01-20 16:32:15'),

(8407, 7009, 4, 480.00, 6015, NULL, NULL, '2026-01-20 16:56:16'),

(8408, 7002, 3, 35.00, 6015, 9000, NULL, '2026-01-20 16:01:17'),

(8409, 7024, 1, 415.00, 6015, 9015, NULL, '2026-01-20 15:32:18'),

(8410, 7004, 4, 60.00, 6015, 9001, NULL, '2026-01-20 12:13:19'),

(8411, 7022, 5, 260.00, 6015, NULL, NULL, '2026-01-20 14:03:20'),

(8412, 7010, 1, 420.00, 6015, NULL, NULL, '2026-01-20 13:31:21'),

(8413, 7000, 3, 40.00, 6016, 9000, NULL, '2026-01-21 18:36:00'),

(8414, 7027, 2, 3100.00, 6016, NULL, NULL, '2026-01-21 09:37:01'),

(8415, 7021, 4, 52.00, 6016, NULL, NULL, '2026-01-21 11:33:02'),

(8416, 7008, 5, 250.00, 6016, NULL, NULL, '2026-01-21 15:09:03'),

(8417, 7001, 2, 30.00, 6016, 9000, NULL, '2026-01-21 09:36:04'),

(8418, 7015, 1, 28.00, 6016, NULL, NULL, '2026-01-21 12:01:05'),

(8419, 7002, 4, 35.00, 6016, 9000, NULL, '2026-01-21 14:26:06'),

(8420, 7000, 2, 40.00, 6016, 9000, NULL, '2026-01-21 15:44:07'),

(8421, 7021, 2, 52.00, 6016, NULL, NULL, '2026-01-21 15:32:08'),

(8422, 7035, 5, 185.00, 6016, NULL, NULL, '2026-01-21 16:55:09'),

(8423, 7000, 1, 40.00, 6016, 9000, NULL, '2026-01-21 11:33:10'),

(8424, 7000, 2, 40.00, 6016, 9000, NULL, '2026-01-21 17:20:11'),

(8425, 7022, 4, 260.00, 6016, NULL, NULL, '2026-01-21 17:24:12'),

(8426, 7007, 3, 55.00, 6016, NULL, NULL, '2026-01-21 11:29:13'),

(8427, 7015, 5, 28.00, 6016, NULL, NULL, '2026-01-21 14:34:14'),

(8428, 7023, 3, 470.00, 6016, NULL, NULL, '2026-01-21 13:39:15'),

(8429, 7017, 4, 115.00, 6016, NULL, NULL, '2026-01-21 12:15:16'),

(8430, 7021, 3, 52.00, 6016, NULL, NULL, '2026-01-21 17:19:17'),

(8431, 7015, 2, 28.00, 6016, NULL, NULL, '2026-01-21 13:49:18'),

(8432, 7018, 3, 58.00, 6016, NULL, NULL, '2026-01-21 12:44:19'),

(8433, 7003, 4, 120.00, 6016, 9001, NULL, '2026-01-21 14:30:20'),

(8434, 7009, 3, 480.00, 6016, NULL, NULL, '2026-01-21 17:59:21'),

(8435, 7006, 3, 110.00, 6016, NULL, NULL, '2026-01-21 13:07:22'),

(8436, 7013, 5, 3200.00, 6016, NULL, NULL, '2026-01-21 17:24:23'),

(8437, 7006, 4, 110.00, 6016, NULL, NULL, '2026-01-21 14:49:24'),

(8438, 7030, 2, 125.00, 6016, NULL, NULL, '2026-01-21 13:02:25'),

(8439, 7015, 3, 28.00, 6016, NULL, NULL, '2026-01-21 10:22:26'),

(8440, 7002, 4, 35.00, 6016, 9000, NULL, '2026-01-21 13:47:27'),

(8441, 7031, 4, 90.00, 6016, NULL, NULL, '2026-01-21 12:12:28'),

(8442, 7023, 5, 470.00, 6016, NULL, NULL, '2026-01-21 13:59:29'),

(8443, 7016, 4, 33.00, 6017, 9004, NULL, '2026-01-22 17:33:00'),

(8444, 7007, 4, 55.00, 6017, NULL, NULL, '2026-01-22 11:54:01'),

(8445, 7025, 5, 175.00, 6017, NULL, NULL, '2026-01-22 16:17:02'),

(8446, 7032, 2, 58.00, 6017, NULL, NULL, '2026-01-22 10:21:03'),

(8447, 7028, 2, 52000.00, 6017, NULL, NULL, '2026-01-22 16:41:04'),

(8448, 7029, 3, 12000.00, 6017, NULL, NULL, '2026-01-22 11:00:05'),

(8449, 7005, 3, 85.00, 6017, NULL, NULL, '2026-01-22 13:36:06'),

(8450, 7004, 2, 60.00, 6017, 9001, NULL, '2026-01-22 11:39:07'),

(8451, 7021, 4, 52.00, 6017, NULL, NULL, '2026-01-22 15:32:08'),

(8452, 7034, 3, 45.00, 6017, NULL, NULL, '2026-01-22 10:25:09'),

(8453, 7000, 1, 40.00, 6017, 9000, NULL, '2026-01-22 11:08:10'),

(8454, 7004, 4, 60.00, 6017, 9001, NULL, '2026-01-22 14:59:11'),

(8455, 7033, 2, 270.00, 6017, NULL, NULL, '2026-01-22 09:16:12'),

(8456, 7034, 4, 45.00, 6017, NULL, NULL, '2026-01-22 12:28:13'),

(8457, 7017, 3, 115.00, 6017, NULL, NULL, '2026-01-22 14:19:14'),

(8458, 7034, 5, 45.00, 6017, NULL, NULL, '2026-01-22 18:00:15'),

(8459, 7016, 3, 33.00, 6017, 9004, NULL, '2026-01-22 14:44:16'),

(8460, 7004, 2, 60.00, 6017, 9001, NULL, '2026-01-22 09:42:17'),

(8461, 7019, 1, 88.00, 6017, NULL, NULL, '2026-01-22 16:19:18'),

(8462, 7003, 2, 120.00, 6017, 9001, NULL, '2026-01-22 15:43:19'),

(8463, 7010, 5, 420.00, 6017, NULL, NULL, '2026-01-22 13:44:20'),

(8464, 7013, 1, 3200.00, 6017, NULL, NULL, '2026-01-22 13:23:21'),

(8465, 7001, 5, 30.00, 6017, 9000, NULL, '2026-01-22 12:14:22'),

(8466, 7004, 1, 60.00, 6018, 9001, NULL, '2026-01-23 13:26:00'),

(8467, 7011, 2, 180.00, 6018, NULL, NULL, '2026-01-23 11:49:01'),

(8468, 7009, 4, 480.00, 6018, NULL, NULL, '2026-01-23 14:57:02'),

(8469, 7020, 4, 105.00, 6018, NULL, NULL, '2026-01-23 16:55:03'),

(8470, 7001, 4, 30.00, 6018, 9000, NULL, '2026-01-23 15:05:04'),

(8471, 7003, 5, 120.00, 6018, 9001, NULL, '2026-01-23 11:41:05'),

(8472, 7032, 3, 58.00, 6018, NULL, NULL, '2026-01-23 10:11:06'),

(8473, 7018, 5, 58.00, 6018, NULL, NULL, '2026-01-23 15:33:07'),

(8474, 7022, 2, 260.00, 6018, NULL, NULL, '2026-01-23 12:53:08'),

(8475, 7008, 1, 250.00, 6018, NULL, NULL, '2026-01-23 09:19:09'),

(8476, 7004, 4, 60.00, 6018, 9001, NULL, '2026-01-23 17:27:10'),

(8477, 7007, 5, 55.00, 6018, NULL, NULL, '2026-01-23 15:52:11'),

(8478, 7021, 2, 52.00, 6018, NULL, NULL, '2026-01-23 12:29:12'),

(8479, 7010, 3, 420.00, 6018, NULL, NULL, '2026-01-23 11:17:13'),

(8480, 7016, 2, 33.00, 6018, 9004, NULL, '2026-01-23 10:02:14'),

(8481, 7016, 4, 33.00, 6018, 9004, NULL, '2026-01-23 18:49:15'),

(8482, 7029, 1, 12000.00, 6018, NULL, NULL, '2026-01-23 12:13:16'),

(8483, 7014, 1, 42.00, 6018, NULL, NULL, '2026-01-23 10:38:17'),

(8484, 7021, 1, 52.00, 6018, NULL, NULL, '2026-01-23 16:38:18'),

(8485, 7007, 1, 55.00, 6018, NULL, NULL, '2026-01-23 12:47:19'),

(8486, 7020, 1, 105.00, 6018, NULL, NULL, '2026-01-23 15:28:20'),

(8487, 7020, 2, 105.00, 6018, NULL, NULL, '2026-01-23 17:13:21'),

(8488, 7027, 1, 3100.00, 6018, NULL, NULL, '2026-01-23 11:32:22'),

(8489, 7006, 3, 110.00, 6018, NULL, NULL, '2026-01-23 12:52:23'),

(8490, 7003, 5, 120.00, 6018, 9001, NULL, '2026-01-23 14:36:24'),

(8491, 7007, 5, 55.00, 6018, NULL, NULL, '2026-01-23 14:15:25'),

(8492, 7004, 3, 60.00, 6018, 9001, NULL, '2026-01-23 11:42:26'),

(8493, 7022, 5, 260.00, 6018, NULL, NULL, '2026-01-23 12:26:27'),

(8494, 7033, 5, 270.00, 6019, NULL, NULL, '2026-01-24 14:49:00'),

(8495, 7013, 3, 3200.00, 6019, NULL, NULL, '2026-01-24 15:29:01'),

(8496, 7019, 5, 88.00, 6019, NULL, NULL, '2026-01-24 14:19:02'),

(8497, 7017, 3, 115.00, 6019, NULL, NULL, '2026-01-24 14:32:03'),

(8498, 7029, 4, 12000.00, 6019, NULL, NULL, '2026-01-24 16:06:04'),

(8499, 7025, 4, 175.00, 6019, NULL, NULL, '2026-01-24 14:58:05'),

(8500, 7035, 2, 185.00, 6019, NULL, NULL, '2026-01-24 14:20:06'),

(8501, 7027, 4, 3100.00, 6019, NULL, NULL, '2026-01-24 09:36:07'),

(8502, 7030, 2, 125.00, 6019, NULL, NULL, '2026-01-24 11:01:08'),

(8503, 7015, 3, 28.00, 6019, NULL, NULL, '2026-01-24 17:59:09'),

(8504, 7026, 5, 8200.00, 6019, 9016, NULL, '2026-01-24 18:46:10'),

(8505, 7003, 4, 120.00, 6019, 9001, NULL, '2026-01-24 13:09:11'),

(8506, 7003, 2, 120.00, 6019, 9001, NULL, '2026-01-24 14:14:12'),

(8507, 7016, 4, 33.00, 6019, 9004, NULL, '2026-01-24 18:53:13'),

(8508, 7026, 2, 8200.00, 6019, 9016, NULL, '2026-01-24 16:35:14'),

(8509, 7031, 3, 90.00, 6019, NULL, NULL, '2026-01-24 13:48:15'),

(8510, 7011, 4, 180.00, 6019, NULL, NULL, '2026-01-24 16:29:16'),

(8511, 7031, 2, 90.00, 6019, NULL, NULL, '2026-01-24 14:10:17'),

(8512, 7008, 2, 250.00, 6019, NULL, NULL, '2026-01-24 17:31:18'),

(8513, 7033, 2, 270.00, 6019, NULL, NULL, '2026-01-24 17:41:19'),

(8514, 7030, 1, 125.00, 6019, NULL, NULL, '2026-01-24 17:02:20'),

(8515, 7021, 1, 52.00, 6019, NULL, NULL, '2026-01-24 09:48:21'),

(8516, 7009, 1, 480.00, 6019, NULL, NULL, '2026-01-24 15:08:22'),

(8517, 7025, 2, 175.00, 6019, NULL, NULL, '2026-01-24 10:45:23'),

(8518, 7026, 2, 8200.00, 6019, 9016, NULL, '2026-01-24 09:13:24'),

(8519, 7026, 5, 8200.00, 6019, 9016, NULL, '2026-01-24 16:23:25'),

(8520, 7010, 1, 420.00, 6019, NULL, NULL, '2026-01-24 18:40:26'),

(8521, 7021, 5, 52.00, 6019, NULL, NULL, '2026-01-24 16:42:27'),

(8522, 7013, 4, 3200.00, 6019, NULL, NULL, '2026-01-24 09:00:28'),

(8523, 7026, 5, 8200.00, 6019, 9016, NULL, '2026-01-24 17:26:29'),

(8524, 7017, 2, 115.00, 6020, NULL, NULL, '2026-01-25 14:01:00'),

(8525, 7003, 2, 120.00, 6020, 9001, NULL, '2026-01-25 18:09:01'),

(8526, 7012, 4, 8500.00, 6020, NULL, NULL, '2026-01-25 10:19:02'),

(8527, 7001, 2, 30.00, 6020, 9000, NULL, '2026-01-25 18:15:03'),

(8528, 7013, 5, 3200.00, 6020, NULL, NULL, '2026-01-25 15:43:04'),

(8529, 7005, 5, 85.00, 6020, NULL, NULL, '2026-01-25 14:24:05'),

(8530, 7027, 2, 3100.00, 6020, NULL, NULL, '2026-01-25 10:32:06'),

(8531, 7026, 3, 8200.00, 6020, 9016, NULL, '2026-01-25 09:06:07'),

(8532, 7007, 4, 55.00, 6020, NULL, NULL, '2026-01-25 12:53:08'),

(8533, 7016, 1, 33.00, 6020, 9004, NULL, '2026-01-25 14:38:09'),

(8534, 7007, 5, 55.00, 6020, NULL, NULL, '2026-01-25 18:25:10'),

(8535, 7020, 3, 105.00, 6020, NULL, NULL, '2026-01-25 09:40:11'),

(8536, 7035, 3, 185.00, 6020, NULL, NULL, '2026-01-25 16:31:12'),

(8537, 7018, 2, 58.00, 6020, NULL, NULL, '2026-01-25 14:35:13'),

(8538, 7011, 4, 180.00, 6020, NULL, NULL, '2026-01-25 15:11:14'),

(8539, 7023, 5, 470.00, 6020, NULL, NULL, '2026-01-25 15:05:15'),

(8540, 7030, 5, 125.00, 6020, NULL, NULL, '2026-01-25 13:51:16'),

(8541, 7025, 2, 175.00, 6020, NULL, NULL, '2026-01-25 10:05:17'),

(8542, 7004, 3, 60.00, 6020, 9001, NULL, '2026-01-25 11:24:18'),

(8543, 7026, 2, 8200.00, 6020, 9016, NULL, '2026-01-25 15:20:19'),

(8544, 7004, 3, 60.00, 6020, 9001, NULL, '2026-01-25 10:05:20'),

(8545, 7031, 1, 90.00, 6020, NULL, NULL, '2026-01-25 13:28:21'),

(8546, 7002, 3, 35.00, 6020, 9000, NULL, '2026-01-25 13:06:22'),

(8547, 7034, 2, 45.00, 6020, NULL, NULL, '2026-01-25 10:11:23'),

(8548, 7011, 4, 180.00, 6020, NULL, NULL, '2026-01-25 16:35:24'),

(8549, 7014, 5, 42.00, 6020, NULL, NULL, '2026-01-25 17:26:25'),

(8550, 7004, 3, 60.00, 6021, 9001, NULL, '2026-01-26 15:17:00'),

(8551, 7019, 4, 88.00, 6021, NULL, NULL, '2026-01-26 14:07:01'),

(8552, 7012, 5, 8500.00, 6021, NULL, NULL, '2026-01-26 12:37:02'),

(8553, 7024, 5, 415.00, 6021, 9015, NULL, '2026-01-26 11:43:03'),

(8554, 7021, 5, 52.00, 6021, NULL, NULL, '2026-01-26 09:46:04'),

(8555, 7029, 4, 12000.00, 6021, NULL, NULL, '2026-01-26 12:28:05'),

(8556, 7009, 3, 480.00, 6021, NULL, NULL, '2026-01-26 10:52:06'),

(8557, 7024, 4, 415.00, 6021, 9015, NULL, '2026-01-26 16:08:07'),

(8558, 7009, 3, 480.00, 6021, NULL, NULL, '2026-01-26 12:16:08'),

(8559, 7016, 2, 33.00, 6021, 9004, NULL, '2026-01-26 15:50:09'),

(8560, 7024, 4, 415.00, 6021, 9015, NULL, '2026-01-26 10:28:10'),

(8561, 7020, 5, 105.00, 6021, NULL, NULL, '2026-01-26 16:37:11'),

(8562, 7023, 4, 470.00, 6021, NULL, NULL, '2026-01-26 17:32:12'),

(8563, 7003, 4, 120.00, 6021, 9001, NULL, '2026-01-26 17:02:13'),

(8564, 7012, 3, 8500.00, 6021, NULL, NULL, '2026-01-26 17:38:14'),

(8565, 7018, 1, 58.00, 6021, NULL, NULL, '2026-01-26 10:49:15'),

(8566, 7009, 2, 480.00, 6021, NULL, NULL, '2026-01-26 14:10:16'),

(8567, 7015, 5, 28.00, 6021, NULL, NULL, '2026-01-26 09:36:17'),

(8568, 7012, 4, 8500.00, 6021, NULL, NULL, '2026-01-26 14:50:18'),

(8569, 7034, 4, 45.00, 6021, NULL, NULL, '2026-01-26 10:00:19'),

(8570, 7028, 1, 52000.00, 6021, NULL, NULL, '2026-01-26 13:14:20'),

(8571, 7013, 5, 3200.00, 6021, NULL, NULL, '2026-01-26 17:35:21'),

(8572, 7011, 5, 180.00, 6021, NULL, NULL, '2026-01-26 18:14:22'),

(8573, 7027, 4, 3100.00, 6021, NULL, NULL, '2026-01-26 14:25:23'),

(8574, 7004, 4, 60.00, 6021, 9001, NULL, '2026-01-26 18:44:24'),

(8575, 7035, 5, 185.00, 6021, NULL, NULL, '2026-01-26 11:22:25'),

(8576, 7000, 1, 40.00, 6021, 9000, NULL, '2026-01-26 16:06:26'),

(8577, 7003, 5, 120.00, 6022, 9001, NULL, '2026-01-27 10:51:00'),

(8578, 7021, 5, 52.00, 6022, NULL, NULL, '2026-01-27 11:23:01'),

(8579, 7025, 3, 175.00, 6022, NULL, NULL, '2026-01-27 12:29:02'),

(8580, 7001, 1, 30.00, 6022, 9000, NULL, '2026-01-27 13:42:03'),

(8581, 7018, 4, 58.00, 6022, NULL, NULL, '2026-01-27 17:40:04'),

(8582, 7026, 3, 8200.00, 6022, 9016, NULL, '2026-01-27 18:24:05'),

(8583, 7035, 5, 185.00, 6022, NULL, NULL, '2026-01-27 15:37:06'),

(8584, 7025, 1, 175.00, 6022, NULL, NULL, '2026-01-27 14:22:07'),

(8585, 7013, 4, 3200.00, 6022, NULL, NULL, '2026-01-27 18:11:08'),

(8586, 7003, 3, 120.00, 6022, 9001, NULL, '2026-01-27 18:37:09'),

(8587, 7009, 1, 480.00, 6022, NULL, NULL, '2026-01-27 11:20:10'),

(8588, 7009, 1, 480.00, 6022, NULL, NULL, '2026-01-27 12:19:11'),

(8589, 7002, 1, 35.00, 6022, 9000, NULL, '2026-01-27 11:23:12'),

(8590, 7027, 2, 3100.00, 6022, NULL, NULL, '2026-01-27 17:24:13'),

(8591, 7013, 4, 3200.00, 6022, NULL, NULL, '2026-01-27 18:08:14'),

(8592, 7000, 5, 40.00, 6022, 9000, NULL, '2026-01-27 15:27:15'),

(8593, 7009, 2, 480.00, 6022, NULL, NULL, '2026-01-27 16:40:16'),

(8594, 7008, 5, 250.00, 6022, NULL, NULL, '2026-01-27 11:35:17'),

(8595, 7011, 2, 180.00, 6022, NULL, NULL, '2026-01-27 16:18:18'),

(8596, 7001, 2, 30.00, 6022, 9000, NULL, '2026-01-27 11:20:19'),

(8597, 7030, 4, 125.00, 6022, NULL, NULL, '2026-01-27 18:03:20'),

(8598, 7003, 3, 120.00, 6022, 9001, NULL, '2026-01-27 09:31:21'),

(8599, 7031, 2, 90.00, 6022, NULL, NULL, '2026-01-27 12:52:22'),

(8600, 7031, 3, 90.00, 6023, NULL, NULL, '2026-01-28 18:17:00'),

(8601, 7021, 5, 52.00, 6023, NULL, NULL, '2026-01-28 10:08:01'),

(8602, 7021, 4, 52.00, 6023, NULL, NULL, '2026-01-28 09:17:02'),

(8603, 7035, 2, 185.00, 6023, NULL, NULL, '2026-01-28 11:15:03'),

(8604, 7016, 2, 33.00, 6023, 9004, NULL, '2026-01-28 14:53:04'),

(8605, 7021, 2, 52.00, 6023, NULL, NULL, '2026-01-28 15:31:05'),

(8606, 7006, 2, 110.00, 6023, NULL, NULL, '2026-01-28 18:40:06'),

(8607, 7008, 3, 250.00, 6023, NULL, NULL, '2026-01-28 15:24:07'),

(8608, 7013, 4, 3200.00, 6023, NULL, NULL, '2026-01-28 10:40:08'),

(8609, 7008, 1, 250.00, 6023, NULL, NULL, '2026-01-28 15:32:09'),

(8610, 7012, 3, 8500.00, 6023, NULL, NULL, '2026-01-28 14:29:10'),

(8611, 7003, 4, 120.00, 6023, 9001, NULL, '2026-01-28 14:37:11'),

(8612, 7018, 1, 58.00, 6023, NULL, NULL, '2026-01-28 10:46:12'),

(8613, 7028, 4, 52000.00, 6023, NULL, NULL, '2026-01-28 14:54:13'),

(8614, 7015, 1, 28.00, 6023, NULL, NULL, '2026-01-28 17:25:14'),

(8615, 7031, 2, 90.00, 6023, NULL, NULL, '2026-01-28 15:52:15'),

(8616, 7003, 2, 120.00, 6023, 9001, NULL, '2026-01-28 16:17:16'),

(8617, 7000, 3, 40.00, 6023, 9000, NULL, '2026-01-28 13:21:17'),

(8618, 7028, 5, 52000.00, 6023, NULL, NULL, '2026-01-28 18:08:18'),

(8619, 7029, 5, 12000.00, 6023, NULL, NULL, '2026-01-28 16:50:19'),

(8620, 7029, 3, 12000.00, 6023, NULL, NULL, '2026-01-28 09:02:20'),

(8621, 7000, 1, 40.00, 6023, 9000, NULL, '2026-01-28 16:01:21'),

(8622, 7024, 1, 415.00, 6023, 9015, NULL, '2026-01-28 11:28:22'),

(8623, 7024, 4, 415.00, 6023, 9015, NULL, '2026-01-28 09:27:23'),

(8624, 7035, 2, 185.00, 6023, NULL, NULL, '2026-01-28 11:56:24'),

(8625, 7003, 3, 120.00, 6023, 9001, NULL, '2026-01-28 11:55:25'),

(8626, 7007, 3, 55.00, 6023, NULL, NULL, '2026-01-28 10:41:26'),

(8627, 7031, 3, 90.00, 6023, NULL, NULL, '2026-01-28 13:05:27'),

(8628, 7009, 3, 480.00, 6023, NULL, NULL, '2026-01-28 11:03:28'),

(8629, 7013, 4, 3200.00, 6023, NULL, NULL, '2026-01-28 13:46:29'),

(8630, 7029, 2, 12000.00, 6023, NULL, NULL, '2026-01-28 15:41:30'),

(8631, 7008, 2, 250.00, 6024, NULL, NULL, '2026-01-29 17:38:00'),

(8632, 7003, 5, 120.00, 6024, 9001, NULL, '2026-01-29 18:18:01'),

(8633, 7032, 1, 58.00, 6024, NULL, NULL, '2026-01-29 13:13:02'),

(8634, 7029, 5, 12000.00, 6024, NULL, NULL, '2026-01-29 18:32:03'),

(8635, 7026, 2, 8200.00, 6024, 9016, NULL, '2026-01-29 15:18:04'),

(8636, 7008, 1, 250.00, 6024, NULL, NULL, '2026-01-29 12:31:05'),

(8637, 7017, 4, 115.00, 6024, NULL, NULL, '2026-01-29 10:15:06'),

(8638, 7005, 4, 85.00, 6024, NULL, NULL, '2026-01-29 18:04:07'),

(8639, 7006, 5, 110.00, 6024, NULL, NULL, '2026-01-29 09:23:08'),

(8640, 7016, 3, 33.00, 6024, 9004, NULL, '2026-01-29 11:24:09'),

(8641, 7029, 5, 12000.00, 6024, NULL, NULL, '2026-01-29 15:23:10'),

(8642, 7008, 5, 250.00, 6024, NULL, NULL, '2026-01-29 11:48:11'),

(8643, 7001, 4, 30.00, 6024, 9000, NULL, '2026-01-29 10:01:12'),

(8644, 7028, 5, 52000.00, 6024, NULL, NULL, '2026-01-29 10:00:13'),

(8645, 7008, 3, 250.00, 6024, NULL, NULL, '2026-01-29 12:02:14'),

(8646, 7016, 1, 33.00, 6024, 9004, NULL, '2026-01-29 15:32:15'),

(8647, 7001, 3, 30.00, 6024, 9000, NULL, '2026-01-29 17:49:16'),

(8648, 7020, 4, 105.00, 6024, NULL, NULL, '2026-01-29 15:44:17'),

(8649, 7025, 4, 175.00, 6024, NULL, NULL, '2026-01-29 10:40:18'),

(8650, 7007, 5, 55.00, 6024, NULL, NULL, '2026-01-29 17:39:19'),

(8651, 7000, 2, 40.00, 6024, 9000, NULL, '2026-01-29 13:05:20'),

(8652, 7035, 3, 185.00, 6024, NULL, NULL, '2026-01-29 10:32:21'),

(8653, 7024, 2, 415.00, 6024, 9015, NULL, '2026-01-29 11:34:22'),

(8654, 7015, 3, 28.00, 6024, NULL, NULL, '2026-01-29 15:37:23'),

(8655, 7013, 1, 3200.00, 6024, NULL, NULL, '2026-01-29 13:44:24'),

(8656, 7016, 2, 33.00, 6025, 9004, NULL, '2026-01-30 09:30:00'),

(8657, 7009, 3, 480.00, 6025, NULL, NULL, '2026-01-30 15:58:01'),

(8658, 7004, 2, 60.00, 6025, 9001, NULL, '2026-01-30 11:59:02'),

(8659, 7000, 1, 40.00, 6025, 9000, NULL, '2026-01-30 17:51:03'),

(8660, 7032, 4, 58.00, 6025, NULL, NULL, '2026-01-30 12:20:04'),

(8661, 7029, 2, 12000.00, 6025, NULL, NULL, '2026-01-30 15:58:05'),

(8662, 7000, 3, 40.00, 6025, 9000, NULL, '2026-01-30 13:52:06'),

(8663, 7027, 1, 3100.00, 6025, NULL, NULL, '2026-01-30 18:23:07'),

(8664, 7012, 1, 8500.00, 6025, NULL, NULL, '2026-01-30 17:43:08'),

(8665, 7002, 1, 35.00, 6025, 9000, NULL, '2026-01-30 11:14:09'),

(8666, 7020, 5, 105.00, 6025, NULL, NULL, '2026-01-30 09:25:10'),

(8667, 7016, 1, 33.00, 6025, 9004, NULL, '2026-01-30 16:55:11'),

(8668, 7005, 3, 85.00, 6025, NULL, NULL, '2026-01-30 13:20:12'),

(8669, 7027, 1, 3100.00, 6025, NULL, NULL, '2026-01-30 17:29:13'),

(8670, 7029, 1, 12000.00, 6025, NULL, NULL, '2026-01-30 14:12:14'),

(8671, 7006, 3, 110.00, 6025, NULL, NULL, '2026-01-30 18:50:15'),

(8672, 7003, 3, 120.00, 6025, 9001, NULL, '2026-01-30 18:15:16'),

(8673, 7034, 4, 45.00, 6025, NULL, NULL, '2026-01-30 14:37:17'),

(8674, 7008, 4, 250.00, 6025, NULL, NULL, '2026-01-30 12:46:18'),

(8675, 7028, 5, 52000.00, 6025, NULL, NULL, '2026-01-30 12:09:19'),

(8676, 7009, 1, 480.00, 6025, NULL, NULL, '2026-01-30 15:01:20'),

(8677, 7003, 2, 120.00, 6025, 9001, NULL, '2026-01-30 17:22:21'),

(8678, 7029, 1, 12000.00, 6025, NULL, NULL, '2026-01-30 14:00:22'),

(8679, 7012, 4, 8500.00, 6025, NULL, NULL, '2026-01-30 13:06:23'),

(8680, 7030, 2, 125.00, 6025, NULL, NULL, '2026-01-30 17:15:24'),

(8681, 7030, 3, 125.00, 6026, NULL, NULL, '2026-01-31 18:02:00'),

(8682, 7027, 2, 3100.00, 6026, NULL, NULL, '2026-01-31 14:09:01'),

(8683, 7007, 1, 55.00, 6026, NULL, NULL, '2026-01-31 12:22:02'),

(8684, 7016, 4, 33.00, 6026, 9004, NULL, '2026-01-31 17:03:03'),

(8685, 7007, 3, 55.00, 6026, NULL, NULL, '2026-01-31 13:52:04'),

(8686, 7008, 2, 250.00, 6026, NULL, NULL, '2026-01-31 09:25:05'),

(8687, 7012, 4, 8500.00, 6026, NULL, NULL, '2026-01-31 17:47:06'),

(8688, 7034, 5, 45.00, 6026, NULL, NULL, '2026-01-31 12:06:07'),

(8689, 7012, 4, 8500.00, 6026, NULL, NULL, '2026-01-31 10:51:08'),

(8690, 7021, 2, 52.00, 6026, NULL, NULL, '2026-01-31 10:00:09'),

(8691, 7007, 1, 55.00, 6026, NULL, NULL, '2026-01-31 12:08:10'),

(8692, 7000, 2, 40.00, 6026, 9000, NULL, '2026-01-31 15:23:11'),

(8693, 7013, 1, 3200.00, 6026, NULL, NULL, '2026-01-31 18:37:12'),

(8694, 7011, 3, 180.00, 6026, NULL, NULL, '2026-01-31 10:01:13'),

(8695, 7026, 1, 8200.00, 6026, 9016, NULL, '2026-01-31 12:57:14'),

(8696, 7018, 4, 58.00, 6026, NULL, NULL, '2026-01-31 11:05:15'),

(8697, 7016, 3, 33.00, 6026, 9004, NULL, '2026-01-31 10:02:16'),

(8698, 7030, 4, 125.00, 6026, NULL, NULL, '2026-01-31 09:10:17'),

(8699, 7028, 5, 52000.00, 6026, NULL, NULL, '2026-01-31 15:52:18'),

(8700, 7026, 4, 8200.00, 6026, 9016, NULL, '2026-01-31 16:01:19'),

(8701, 7013, 4, 3200.00, 6026, NULL, NULL, '2026-01-31 15:11:20'),

(8702, 7004, 3, 60.00, 6026, 9001, NULL, '2026-01-31 12:58:21'),

(8703, 7002, 2, 35.00, 6026, 9000, NULL, '2026-01-31 13:17:22'),

(8704, 7026, 4, 8200.00, 6026, 9016, NULL, '2026-01-31 11:02:23'),

(8705, 7027, 3, 3100.00, 6027, NULL, NULL, '2026-02-01 18:01:00'),

(8706, 7011, 3, 180.00, 6027, NULL, NULL, '2026-02-01 18:36:01'),

(8707, 7026, 2, 8200.00, 6027, 9016, NULL, '2026-02-01 18:12:02'),

(8708, 7005, 4, 85.00, 6027, NULL, NULL, '2026-02-01 17:19:03'),

(8709, 7022, 2, 260.00, 6027, NULL, NULL, '2026-02-01 16:02:04'),

(8710, 7005, 1, 85.00, 6027, NULL, NULL, '2026-02-01 09:14:05'),

(8711, 7012, 5, 8500.00, 6027, NULL, NULL, '2026-02-01 12:01:06'),

(8712, 7014, 5, 42.00, 6027, NULL, NULL, '2026-02-01 16:00:07'),

(8713, 7003, 3, 120.00, 6027, 9001, NULL, '2026-02-01 18:12:08'),

(8714, 7015, 2, 28.00, 6027, NULL, NULL, '2026-02-01 14:45:09'),

(8715, 7016, 2, 33.00, 6027, 9004, NULL, '2026-02-01 14:03:10'),

(8716, 7030, 1, 125.00, 6027, NULL, NULL, '2026-02-01 11:37:11'),

(8717, 7000, 2, 40.00, 6027, 9000, NULL, '2026-02-01 10:54:12'),

(8718, 7005, 5, 85.00, 6027, NULL, NULL, '2026-02-01 14:04:13'),

(8719, 7035, 3, 185.00, 6027, NULL, NULL, '2026-02-01 15:37:14'),

(8720, 7014, 1, 42.00, 6027, NULL, NULL, '2026-02-01 14:19:15'),

(8721, 7003, 3, 120.00, 6027, 9001, NULL, '2026-02-01 11:10:16'),

(8722, 7003, 4, 120.00, 6027, 9001, NULL, '2026-02-01 16:41:17'),

(8723, 7016, 3, 33.00, 6027, 9004, NULL, '2026-02-01 11:45:18'),

(8724, 7021, 5, 52.00, 6027, NULL, NULL, '2026-02-01 18:50:19'),

(8725, 7021, 3, 52.00, 6027, NULL, NULL, '2026-02-01 12:42:20'),

(8726, 7029, 5, 12000.00, 6027, NULL, NULL, '2026-02-01 11:24:21'),

(8727, 7019, 3, 88.00, 6027, NULL, NULL, '2026-02-01 13:08:22'),

(8728, 7003, 2, 120.00, 6027, 9001, NULL, '2026-02-01 09:44:23'),

(8729, 7030, 5, 125.00, 6027, NULL, NULL, '2026-02-01 15:54:24'),

(8730, 7017, 4, 115.00, 6028, NULL, NULL, '2026-02-02 11:38:00'),

(8731, 7014, 4, 42.00, 6028, NULL, NULL, '2026-02-02 11:03:01'),

(8732, 7034, 1, 45.00, 6028, NULL, NULL, '2026-02-02 14:13:02'),

(8733, 7014, 2, 42.00, 6028, NULL, NULL, '2026-02-02 15:44:03'),

(8734, 7025, 5, 175.00, 6028, NULL, NULL, '2026-02-02 17:16:04'),

(8735, 7000, 3, 40.00, 6028, 9000, NULL, '2026-02-02 13:15:05'),

(8736, 7010, 1, 420.00, 6028, NULL, NULL, '2026-02-02 09:25:06'),

(8737, 7014, 5, 42.00, 6028, NULL, NULL, '2026-02-02 17:53:07'),

(8738, 7005, 4, 85.00, 6028, NULL, NULL, '2026-02-02 11:03:08'),

(8739, 7006, 3, 110.00, 6028, NULL, NULL, '2026-02-02 09:27:09'),

(8740, 7031, 1, 90.00, 6028, NULL, NULL, '2026-02-02 13:52:10'),

(8741, 7002, 5, 35.00, 6028, 9000, NULL, '2026-02-02 16:12:11'),

(8742, 7031, 1, 90.00, 6028, NULL, NULL, '2026-02-02 09:13:12'),

(8743, 7018, 2, 58.00, 6028, NULL, NULL, '2026-02-02 13:05:13'),

(8744, 7015, 4, 28.00, 6028, NULL, NULL, '2026-02-02 10:19:14'),

(8745, 7016, 4, 33.00, 6028, 9004, NULL, '2026-02-02 16:31:15'),

(8746, 7014, 3, 42.00, 6028, NULL, NULL, '2026-02-02 10:41:16'),

(8747, 7023, 5, 470.00, 6028, NULL, NULL, '2026-02-02 15:11:17'),

(8748, 7002, 3, 35.00, 6028, 9000, NULL, '2026-02-02 15:23:18'),

(8749, 7013, 2, 3200.00, 6028, NULL, NULL, '2026-02-02 16:02:19'),

(8750, 7024, 3, 415.00, 6028, 9015, NULL, '2026-02-02 16:29:20'),

(8751, 7004, 3, 60.00, 6028, 9001, NULL, '2026-02-02 12:53:21'),

(8752, 7028, 3, 52000.00, 6028, NULL, NULL, '2026-02-02 18:03:22'),

(8753, 7003, 2, 120.00, 6028, 9001, NULL, '2026-02-02 10:05:23'),

(8754, 7000, 3, 40.00, 6028, 9000, NULL, '2026-02-02 17:26:24'),

(8755, 7028, 5, 52000.00, 6028, NULL, NULL, '2026-02-02 12:35:25'),

(8756, 7017, 1, 115.00, 6028, NULL, NULL, '2026-02-02 15:52:26'),

(8757, 7030, 5, 125.00, 6028, NULL, NULL, '2026-02-02 15:34:27'),

(8758, 7027, 4, 3100.00, 6028, NULL, NULL, '2026-02-02 18:56:28'),

(8759, 7032, 2, 58.00, 6028, NULL, NULL, '2026-02-02 16:19:29'),

(8760, 7009, 1, 480.00, 6028, NULL, NULL, '2026-02-02 15:57:30'),

(8761, 7030, 1, 125.00, 6029, NULL, NULL, '2026-02-03 15:56:00'),

(8762, 7018, 3, 58.00, 6029, NULL, NULL, '2026-02-03 12:03:01'),

(8763, 7001, 4, 30.00, 6029, 9000, NULL, '2026-02-03 13:57:02'),

(8764, 7031, 3, 90.00, 6029, NULL, NULL, '2026-02-03 09:21:03'),

(8765, 7033, 3, 270.00, 6029, NULL, NULL, '2026-02-03 13:17:04'),

(8766, 7004, 4, 60.00, 6029, 9001, NULL, '2026-02-03 10:55:05'),

(8767, 7016, 2, 33.00, 6029, 9004, NULL, '2026-02-03 11:19:06'),

(8768, 7024, 4, 415.00, 6029, 9015, NULL, '2026-02-03 14:17:07'),

(8769, 7012, 4, 8500.00, 6029, NULL, NULL, '2026-02-03 18:41:08'),

(8770, 7026, 1, 8200.00, 6029, 9016, NULL, '2026-02-03 12:28:09'),

(8771, 7017, 2, 115.00, 6029, NULL, NULL, '2026-02-03 15:47:10'),

(8772, 7030, 4, 125.00, 6029, NULL, NULL, '2026-02-03 17:55:11'),

(8773, 7018, 3, 58.00, 6029, NULL, NULL, '2026-02-03 09:32:12'),

(8774, 7026, 2, 8200.00, 6029, 9016, NULL, '2026-02-03 10:19:13'),

(8775, 7023, 5, 470.00, 6029, NULL, NULL, '2026-02-03 15:08:14'),

(8776, 7035, 5, 185.00, 6029, NULL, NULL, '2026-02-03 18:01:15'),

(8777, 7008, 2, 250.00, 6029, NULL, NULL, '2026-02-03 12:56:16'),

(8778, 7006, 2, 110.00, 6029, NULL, NULL, '2026-02-03 09:15:17'),

(8779, 7017, 1, 115.00, 6029, NULL, NULL, '2026-02-03 16:03:18'),

(8780, 7015, 3, 28.00, 6029, NULL, NULL, '2026-02-03 12:17:19'),

(8781, 7023, 3, 470.00, 6029, NULL, NULL, '2026-02-03 16:32:20'),

(8782, 7014, 4, 42.00, 6029, NULL, NULL, '2026-02-03 10:43:21'),

(8783, 7012, 1, 8500.00, 6029, NULL, NULL, '2026-02-03 12:23:22'),

(8784, 7033, 4, 270.00, 6029, NULL, NULL, '2026-02-03 18:28:23'),

(8785, 7032, 2, 58.00, 6029, NULL, NULL, '2026-02-03 16:37:24'),

(8786, 7024, 5, 415.00, 6029, 9015, NULL, '2026-02-03 14:22:25'),

(8787, 7020, 2, 105.00, 6029, NULL, NULL, '2026-02-03 13:47:26'),

(8788, 7000, 1, 40.00, 6029, 9000, NULL, '2026-02-03 13:01:27'),

(8789, 7035, 4, 185.00, 6029, NULL, NULL, '2026-02-03 09:10:28'),

(8790, 7002, 3, 35.00, 6030, 9000, NULL, '2026-02-04 11:46:00'),

(8791, 7025, 1, 175.00, 6030, NULL, NULL, '2026-02-04 16:18:01'),

(8792, 7031, 3, 90.00, 6030, NULL, NULL, '2026-02-04 15:25:02'),

(8793, 7012, 4, 8500.00, 6030, NULL, NULL, '2026-02-04 09:37:03'),

(8794, 7000, 5, 40.00, 6030, 9000, NULL, '2026-02-04 12:21:04'),

(8795, 7024, 2, 415.00, 6030, 9015, NULL, '2026-02-04 17:40:05'),

(8796, 7013, 4, 3200.00, 6030, NULL, NULL, '2026-02-04 14:32:06'),

(8797, 7033, 3, 270.00, 6030, NULL, NULL, '2026-02-04 11:53:07'),

(8798, 7014, 5, 42.00, 6030, NULL, NULL, '2026-02-04 11:18:08'),

(8799, 7012, 1, 8500.00, 6030, NULL, NULL, '2026-02-04 16:08:09'),

(8800, 7030, 3, 125.00, 6030, NULL, NULL, '2026-02-04 17:48:10'),

(8801, 7022, 2, 260.00, 6030, NULL, NULL, '2026-02-04 14:41:11'),

(8802, 7000, 1, 40.00, 6030, 9000, NULL, '2026-02-04 12:22:12'),

(8803, 7024, 2, 415.00, 6030, 9015, NULL, '2026-02-04 13:26:13'),

(8804, 7016, 3, 33.00, 6030, 9004, NULL, '2026-02-04 14:16:14'),

(8805, 7035, 5, 185.00, 6030, NULL, NULL, '2026-02-04 13:29:15'),

(8806, 7017, 1, 115.00, 6030, NULL, NULL, '2026-02-04 16:03:16'),

(8807, 7015, 5, 28.00, 6030, NULL, NULL, '2026-02-04 18:39:17'),

(8808, 7025, 1, 175.00, 6030, NULL, NULL, '2026-02-04 16:56:18'),

(8809, 7017, 2, 115.00, 6030, NULL, NULL, '2026-02-04 17:07:19'),

(8810, 7005, 4, 85.00, 6030, NULL, NULL, '2026-02-04 17:19:20'),

(8811, 7019, 4, 88.00, 6030, NULL, NULL, '2026-02-04 09:55:21'),

(8812, 7023, 2, 470.00, 6030, NULL, NULL, '2026-02-04 11:12:22'),

(8813, 7016, 3, 33.00, 6030, 9004, NULL, '2026-02-04 15:36:23'),

(8814, 7003, 4, 120.00, 6030, 9001, NULL, '2026-02-04 11:20:24'),

(8815, 7035, 2, 185.00, 6031, NULL, NULL, '2026-02-05 11:58:00'),

(8816, 7001, 4, 30.00, 6031, 9000, NULL, '2026-02-05 09:14:01'),

(8817, 7023, 2, 470.00, 6031, NULL, NULL, '2026-02-05 11:13:02'),

(8818, 7015, 1, 28.00, 6031, NULL, NULL, '2026-02-05 18:32:03'),

(8819, 7001, 2, 30.00, 6031, 9000, NULL, '2026-02-05 10:23:04'),

(8820, 7007, 1, 55.00, 6031, NULL, NULL, '2026-02-05 15:56:05'),

(8821, 7031, 3, 90.00, 6031, NULL, NULL, '2026-02-05 17:39:06'),

(8822, 7005, 1, 85.00, 6031, NULL, NULL, '2026-02-05 18:03:07'),

(8823, 7010, 1, 420.00, 6031, NULL, NULL, '2026-02-05 09:03:08'),

(8824, 7019, 1, 88.00, 6031, NULL, NULL, '2026-02-05 15:28:09'),

(8825, 7024, 4, 415.00, 6031, 9015, NULL, '2026-02-05 10:35:10'),

(8826, 7014, 3, 42.00, 6031, NULL, NULL, '2026-02-05 16:44:11'),

(8827, 7011, 2, 180.00, 6031, NULL, NULL, '2026-02-05 12:44:12'),

(8828, 7016, 1, 33.00, 6031, 9004, NULL, '2026-02-05 13:26:13'),

(8829, 7017, 1, 115.00, 6031, NULL, NULL, '2026-02-05 17:17:14'),

(8830, 7016, 5, 33.00, 6031, 9004, NULL, '2026-02-05 18:44:15'),

(8831, 7024, 2, 415.00, 6031, 9015, NULL, '2026-02-05 15:53:16'),

(8832, 7025, 1, 175.00, 6031, NULL, NULL, '2026-02-05 17:46:17'),

(8833, 7015, 5, 28.00, 6031, NULL, NULL, '2026-02-05 10:18:18'),

(8834, 7006, 1, 110.00, 6031, NULL, NULL, '2026-02-05 10:31:19'),

(8835, 7023, 2, 470.00, 6031, NULL, NULL, '2026-02-05 18:12:20'),

(8836, 7000, 3, 40.00, 6031, 9000, NULL, '2026-02-05 17:12:21'),

(8837, 7002, 3, 35.00, 6031, 9000, NULL, '2026-02-05 15:18:22'),

(8838, 7029, 2, 12000.00, 6031, NULL, NULL, '2026-02-05 09:35:23'),

(8839, 7023, 4, 470.00, 6031, NULL, NULL, '2026-02-05 12:44:24'),

(8840, 7010, 4, 420.00, 6031, NULL, NULL, '2026-02-05 14:15:25'),

(8841, 7026, 4, 8200.00, 6032, 9016, NULL, '2026-02-06 11:07:00'),

(8842, 7006, 2, 110.00, 6032, NULL, NULL, '2026-02-06 09:54:01'),

(8843, 7006, 2, 110.00, 6032, NULL, NULL, '2026-02-06 10:26:02'),

(8844, 7013, 5, 3200.00, 6032, NULL, NULL, '2026-02-06 16:51:03'),

(8845, 7011, 5, 180.00, 6032, NULL, NULL, '2026-02-06 16:11:04'),

(8846, 7000, 5, 40.00, 6032, 9000, NULL, '2026-02-06 15:49:05'),

(8847, 7001, 3, 30.00, 6032, 9000, NULL, '2026-02-06 18:01:06'),

(8848, 7016, 2, 33.00, 6032, 9004, NULL, '2026-02-06 16:58:07'),

(8849, 7018, 4, 58.00, 6032, NULL, NULL, '2026-02-06 10:56:08'),

(8850, 7016, 4, 33.00, 6032, 9004, NULL, '2026-02-06 16:02:09'),

(8851, 7007, 1, 55.00, 6032, NULL, NULL, '2026-02-06 13:41:10'),

(8852, 7028, 3, 52000.00, 6032, NULL, NULL, '2026-02-06 09:45:11'),

(8853, 7024, 5, 415.00, 6032, 9015, NULL, '2026-02-06 18:46:12'),

(8854, 7030, 5, 125.00, 6032, NULL, NULL, '2026-02-06 12:42:13'),

(8855, 7013, 3, 3200.00, 6032, NULL, NULL, '2026-02-06 17:33:14'),

(8856, 7012, 5, 8500.00, 6032, NULL, NULL, '2026-02-06 10:27:15'),

(8857, 7009, 2, 480.00, 6032, NULL, NULL, '2026-02-06 16:22:16'),

(8858, 7013, 4, 3200.00, 6032, NULL, NULL, '2026-02-06 11:53:17'),

(8859, 7035, 5, 185.00, 6032, NULL, NULL, '2026-02-06 18:03:18'),

(8860, 7004, 1, 60.00, 6032, 9001, NULL, '2026-02-06 11:32:19'),

(8861, 7007, 4, 55.00, 6032, NULL, NULL, '2026-02-06 16:55:20'),

(8862, 7029, 2, 12000.00, 6032, NULL, NULL, '2026-02-06 10:48:21'),

(8863, 7000, 4, 40.00, 6032, 9000, NULL, '2026-02-06 14:15:22'),

(8864, 7003, 1, 120.00, 6033, 9001, NULL, '2026-02-07 13:39:00'),

(8865, 7011, 2, 180.00, 6033, NULL, NULL, '2026-02-07 12:07:01'),

(8866, 7003, 4, 120.00, 6033, 9001, NULL, '2026-02-07 12:29:02'),

(8867, 7008, 2, 250.00, 6033, NULL, NULL, '2026-02-07 14:06:03'),

(8868, 7018, 4, 58.00, 6033, NULL, NULL, '2026-02-07 09:59:04'),

(8869, 7023, 5, 470.00, 6033, NULL, NULL, '2026-02-07 10:49:05'),

(8870, 7022, 4, 260.00, 6033, NULL, NULL, '2026-02-07 16:42:06'),

(8871, 7016, 5, 33.00, 6033, 9004, NULL, '2026-02-07 17:08:07'),

(8872, 7024, 4, 415.00, 6033, 9015, NULL, '2026-02-07 09:33:08'),

(8873, 7015, 1, 28.00, 6033, NULL, NULL, '2026-02-07 17:59:09'),

(8874, 7018, 4, 58.00, 6033, NULL, NULL, '2026-02-07 18:30:10'),

(8875, 7003, 5, 120.00, 6033, 9001, NULL, '2026-02-07 11:44:11'),

(8876, 7007, 5, 55.00, 6033, NULL, NULL, '2026-02-07 11:46:12'),

(8877, 7007, 2, 55.00, 6033, NULL, NULL, '2026-02-07 10:24:13'),

(8878, 7017, 5, 115.00, 6033, NULL, NULL, '2026-02-07 18:56:14'),

(8879, 7034, 3, 45.00, 6033, NULL, NULL, '2026-02-07 17:56:15'),

(8880, 7019, 4, 88.00, 6033, NULL, NULL, '2026-02-07 15:38:16'),

(8881, 7001, 2, 30.00, 6033, 9000, NULL, '2026-02-07 13:25:17'),

(8882, 7024, 3, 415.00, 6033, 9015, NULL, '2026-02-07 13:28:18'),

(8883, 7020, 2, 105.00, 6033, NULL, NULL, '2026-02-07 11:26:19'),

(8884, 7001, 5, 30.00, 6033, 9000, NULL, '2026-02-07 17:19:20'),

(8885, 7021, 5, 52.00, 6033, NULL, NULL, '2026-02-07 14:45:21'),

(8886, 7006, 5, 110.00, 6033, NULL, NULL, '2026-02-07 12:12:22'),

(8887, 7025, 2, 175.00, 6033, NULL, NULL, '2026-02-07 18:45:23'),

(8888, 7010, 3, 420.00, 6033, NULL, NULL, '2026-02-07 14:58:24'),

(8889, 7025, 2, 175.00, 6033, NULL, NULL, '2026-02-07 11:32:25'),

(8890, 7005, 5, 85.00, 6033, NULL, NULL, '2026-02-07 14:45:26'),

(8891, 7021, 1, 52.00, 6033, NULL, NULL, '2026-02-07 14:35:27'),

(8892, 7013, 4, 3200.00, 6033, NULL, NULL, '2026-02-07 18:36:28'),

(8893, 7028, 4, 52000.00, 6034, NULL, NULL, '2026-02-08 09:27:00'),

(8894, 7000, 3, 40.00, 6034, 9000, NULL, '2026-02-08 17:16:01'),

(8895, 7007, 2, 55.00, 6034, NULL, NULL, '2026-02-08 11:37:02'),

(8896, 7001, 3, 30.00, 6034, 9000, NULL, '2026-02-08 09:21:03'),

(8897, 7028, 4, 52000.00, 6034, NULL, NULL, '2026-02-08 11:02:04'),

(8898, 7030, 2, 125.00, 6034, NULL, NULL, '2026-02-08 14:38:05'),

(8899, 7011, 1, 180.00, 6034, NULL, NULL, '2026-02-08 18:53:06'),

(8900, 7016, 3, 33.00, 6034, 9004, NULL, '2026-02-08 16:50:07'),

(8901, 7029, 5, 12000.00, 6034, NULL, NULL, '2026-02-08 17:22:08'),

(8902, 7001, 1, 30.00, 6034, 9000, NULL, '2026-02-08 14:33:09'),

(8903, 7025, 2, 175.00, 6034, NULL, NULL, '2026-02-08 11:33:10'),

(8904, 7030, 1, 125.00, 6034, NULL, NULL, '2026-02-08 17:10:11'),

(8905, 7032, 4, 58.00, 6034, NULL, NULL, '2026-02-08 17:34:12'),

(8906, 7012, 4, 8500.00, 6034, NULL, NULL, '2026-02-08 10:22:13'),

(8907, 7033, 2, 270.00, 6034, NULL, NULL, '2026-02-08 12:42:14'),

(8908, 7027, 3, 3100.00, 6034, NULL, NULL, '2026-02-08 14:23:15'),

(8909, 7001, 3, 30.00, 6034, 9000, NULL, '2026-02-08 12:48:16'),

(8910, 7005, 5, 85.00, 6034, NULL, NULL, '2026-02-08 17:30:17'),

(8911, 7024, 5, 415.00, 6034, 9015, NULL, '2026-02-08 09:07:18'),

(8912, 7013, 3, 3200.00, 6034, NULL, NULL, '2026-02-08 16:15:19'),

(8913, 7024, 5, 415.00, 6034, 9015, NULL, '2026-02-08 18:15:20'),

(8914, 7004, 1, 60.00, 6034, 9001, NULL, '2026-02-08 14:24:21'),

(8915, 7032, 1, 58.00, 6034, NULL, NULL, '2026-02-08 15:16:22'),

(8916, 7031, 5, 90.00, 6034, NULL, NULL, '2026-02-08 13:01:23'),

(8917, 7021, 5, 52.00, 6034, NULL, NULL, '2026-02-08 14:32:24'),

(8918, 7013, 5, 3200.00, 6034, NULL, NULL, '2026-02-08 16:31:25'),

(8919, 7029, 1, 12000.00, 6034, NULL, NULL, '2026-02-08 13:57:26'),

(8920, 7013, 2, 3200.00, 6034, NULL, NULL, '2026-02-08 14:32:27'),

(8921, 7031, 5, 90.00, 6035, NULL, NULL, '2026-02-09 13:40:00'),

(8922, 7006, 2, 110.00, 6035, NULL, NULL, '2026-02-09 13:43:01'),

(8923, 7015, 3, 28.00, 6035, NULL, NULL, '2026-02-09 09:35:02'),

(8924, 7016, 5, 33.00, 6035, 9004, NULL, '2026-02-09 11:07:03'),

(8925, 7027, 1, 3100.00, 6035, NULL, NULL, '2026-02-09 09:36:04'),

(8926, 7030, 5, 125.00, 6035, NULL, NULL, '2026-02-09 15:34:05'),

(8927, 7007, 5, 55.00, 6035, NULL, NULL, '2026-02-09 10:19:06'),

(8928, 7017, 2, 115.00, 6035, NULL, NULL, '2026-02-09 14:13:07'),

(8929, 7008, 4, 250.00, 6035, NULL, NULL, '2026-02-09 17:09:08'),

(8930, 7028, 2, 52000.00, 6035, NULL, NULL, '2026-02-09 11:14:09'),

(8931, 7024, 5, 415.00, 6035, 9015, NULL, '2026-02-09 13:12:10'),

(8932, 7001, 1, 30.00, 6035, 9000, NULL, '2026-02-09 11:42:11'),

(8933, 7001, 5, 30.00, 6035, 9000, NULL, '2026-02-09 09:54:12'),

(8934, 7006, 5, 110.00, 6035, NULL, NULL, '2026-02-09 16:41:13'),

(8935, 7005, 5, 85.00, 6035, NULL, NULL, '2026-02-09 10:18:14'),

(8936, 7031, 1, 90.00, 6035, NULL, NULL, '2026-02-09 13:06:15'),

(8937, 7032, 2, 58.00, 6035, NULL, NULL, '2026-02-09 18:31:16'),

(8938, 7016, 3, 33.00, 6035, 9004, NULL, '2026-02-09 14:08:17'),

(8939, 7028, 2, 52000.00, 6035, NULL, NULL, '2026-02-09 10:18:18'),

(8940, 7018, 5, 58.00, 6035, NULL, NULL, '2026-02-09 10:57:19'),

(8941, 7018, 2, 58.00, 6035, NULL, NULL, '2026-02-09 14:31:20'),

(8942, 7016, 4, 33.00, 6035, 9004, NULL, '2026-02-09 14:39:21'),

(8943, 7007, 3, 55.00, 6035, NULL, NULL, '2026-02-09 18:09:22'),

(8944, 7013, 5, 3200.00, 6035, NULL, NULL, '2026-02-09 18:23:23'),

(8945, 7017, 3, 115.00, 6035, NULL, NULL, '2026-02-09 15:10:24'),

(8946, 7001, 1, 30.00, 6035, 9000, NULL, '2026-02-09 14:15:25'),

(8947, 7009, 2, 480.00, 6035, NULL, NULL, '2026-02-09 15:17:26'),

(8948, 7033, 3, 270.00, 6035, NULL, NULL, '2026-02-09 11:43:27'),

(8949, 7012, 3, 8500.00, 6035, NULL, NULL, '2026-02-09 16:29:28'),

(8950, 7004, 4, 60.00, 6035, 9001, NULL, '2026-02-09 14:49:29'),

(8951, 7020, 3, 105.00, 6036, NULL, NULL, '2026-02-10 09:14:00'),

(8952, 7029, 4, 12000.00, 6036, NULL, NULL, '2026-02-10 12:04:01'),

(8953, 7015, 3, 28.00, 6036, NULL, NULL, '2026-02-10 14:14:02'),

(8954, 7035, 1, 185.00, 6036, NULL, NULL, '2026-02-10 12:33:03'),

(8955, 7022, 3, 260.00, 6036, NULL, NULL, '2026-02-10 15:30:04'),

(8956, 7004, 4, 60.00, 6036, 9001, NULL, '2026-02-10 09:02:05'),

(8957, 7019, 3, 88.00, 6036, NULL, NULL, '2026-02-10 10:45:06'),

(8958, 7005, 5, 85.00, 6036, NULL, NULL, '2026-02-10 13:53:07'),

(8959, 7022, 3, 260.00, 6036, NULL, NULL, '2026-02-10 18:34:08'),

(8960, 7024, 5, 415.00, 6036, 9015, NULL, '2026-02-10 11:24:09'),

(8961, 7005, 4, 85.00, 6036, NULL, NULL, '2026-02-10 14:37:10'),

(8962, 7001, 1, 30.00, 6036, 9000, NULL, '2026-02-10 17:16:11'),

(8963, 7007, 4, 55.00, 6036, NULL, NULL, '2026-02-10 12:33:12'),

(8964, 7004, 4, 60.00, 6036, 9001, NULL, '2026-02-10 14:52:13'),

(8965, 7002, 3, 35.00, 6036, 9000, NULL, '2026-02-10 16:50:14'),

(8966, 7024, 4, 415.00, 6036, 9015, NULL, '2026-02-10 18:00:15'),

(8967, 7021, 5, 52.00, 6036, NULL, NULL, '2026-02-10 11:28:16'),

(8968, 7033, 2, 270.00, 6036, NULL, NULL, '2026-02-10 12:04:17'),

(8969, 7017, 5, 115.00, 6036, NULL, NULL, '2026-02-10 13:13:18'),

(8970, 7001, 2, 30.00, 6036, 9000, NULL, '2026-02-10 11:10:19'),

(8971, 7007, 3, 55.00, 6036, NULL, NULL, '2026-02-10 18:45:20'),

(8972, 7021, 1, 52.00, 6036, NULL, NULL, '2026-02-10 12:26:21'),

(8973, 7026, 3, 8200.00, 6036, 9016, NULL, '2026-02-10 10:30:22'),

(8974, 7032, 1, 58.00, 6037, NULL, NULL, '2026-02-11 16:42:00'),

(8975, 7010, 2, 420.00, 6037, NULL, NULL, '2026-02-11 18:34:01'),

(8976, 7018, 1, 58.00, 6037, NULL, NULL, '2026-02-11 15:33:02'),

(8977, 7005, 4, 85.00, 6037, NULL, NULL, '2026-02-11 14:55:03'),

(8978, 7010, 1, 420.00, 6037, NULL, NULL, '2026-02-11 17:27:04'),

(8979, 7025, 2, 175.00, 6037, NULL, NULL, '2026-02-11 16:50:05'),

(8980, 7031, 4, 90.00, 6037, NULL, NULL, '2026-02-11 14:37:06'),

(8981, 7006, 5, 110.00, 6037, NULL, NULL, '2026-02-11 10:27:07'),

(8982, 7024, 2, 415.00, 6037, 9015, NULL, '2026-02-11 13:30:08'),

(8983, 7030, 2, 125.00, 6037, NULL, NULL, '2026-02-11 10:18:09'),

(8984, 7016, 5, 33.00, 6037, 9004, NULL, '2026-02-11 17:26:10'),

(8985, 7022, 3, 260.00, 6037, NULL, NULL, '2026-02-11 12:00:11'),

(8986, 7022, 1, 260.00, 6037, NULL, NULL, '2026-02-11 18:33:12'),

(8987, 7025, 1, 175.00, 6037, NULL, NULL, '2026-02-11 17:00:13'),

(8988, 7028, 4, 52000.00, 6037, NULL, NULL, '2026-02-11 12:44:14'),

(8989, 7001, 3, 30.00, 6037, 9000, NULL, '2026-02-11 15:23:15'),

(8990, 7000, 1, 40.00, 6037, 9000, NULL, '2026-02-11 11:27:16'),

(8991, 7004, 5, 60.00, 6037, 9001, NULL, '2026-02-11 13:16:17'),

(8992, 7030, 5, 125.00, 6037, NULL, NULL, '2026-02-11 15:36:18'),

(8993, 7034, 3, 45.00, 6037, NULL, NULL, '2026-02-11 18:17:19'),

(8994, 7000, 4, 40.00, 6037, 9000, NULL, '2026-02-11 12:26:20'),

(8995, 7000, 5, 40.00, 6037, 9000, NULL, '2026-02-11 17:30:21'),

(8996, 7012, 2, 8500.00, 6037, NULL, NULL, '2026-02-11 14:35:22'),

(8997, 7007, 5, 55.00, 6037, NULL, NULL, '2026-02-11 16:16:23'),

(8998, 7021, 3, 52.00, 6037, NULL, NULL, '2026-02-11 18:22:24'),

(8999, 7012, 4, 8500.00, 6037, NULL, NULL, '2026-02-11 11:54:25'),

(9000, 7035, 1, 185.00, 6037, NULL, NULL, '2026-02-11 12:28:26'),

(9001, 7009, 2, 480.00, 6037, NULL, NULL, '2026-02-11 10:13:27'),

(9002, 7001, 5, 30.00, 6037, 9000, NULL, '2026-02-11 15:50:28'),

(9003, 7022, 3, 260.00, 6037, NULL, NULL, '2026-02-11 17:39:29'),

(9004, 7022, 3, 260.00, 6038, NULL, NULL, '2026-02-12 11:26:00'),

(9005, 7009, 5, 480.00, 6038, NULL, NULL, '2026-02-12 10:35:01'),

(9006, 7010, 1, 420.00, 6038, NULL, NULL, '2026-02-12 17:18:02'),

(9007, 7025, 3, 175.00, 6038, NULL, NULL, '2026-02-12 10:51:03'),

(9008, 7000, 5, 40.00, 6038, 9000, NULL, '2026-02-12 13:56:04'),

(9009, 7000, 5, 40.00, 6038, 9000, NULL, '2026-02-12 18:16:05'),

(9010, 7013, 4, 3200.00, 6038, NULL, NULL, '2026-02-12 15:36:06'),

(9011, 7026, 4, 8200.00, 6038, 9016, NULL, '2026-02-12 12:48:07'),

(9012, 7003, 3, 120.00, 6038, 9001, NULL, '2026-02-12 16:43:08'),

(9013, 7035, 4, 185.00, 6038, NULL, NULL, '2026-02-12 18:55:09'),

(9014, 7005, 1, 85.00, 6038, NULL, NULL, '2026-02-12 16:07:10'),

(9015, 7034, 3, 45.00, 6038, NULL, NULL, '2026-02-12 10:24:11'),

(9016, 7006, 2, 110.00, 6038, NULL, NULL, '2026-02-12 12:51:12'),

(9017, 7027, 3, 3100.00, 6038, NULL, NULL, '2026-02-12 15:22:13'),

(9018, 7020, 5, 105.00, 6038, NULL, NULL, '2026-02-12 17:00:14'),

(9019, 7015, 3, 28.00, 6038, NULL, NULL, '2026-02-12 12:18:15'),

(9020, 7023, 1, 470.00, 6038, NULL, NULL, '2026-02-12 15:43:16'),

(9021, 7011, 3, 180.00, 6038, NULL, NULL, '2026-02-12 10:35:17'),

(9022, 7000, 2, 40.00, 6038, 9000, NULL, '2026-02-12 16:20:18'),

(9023, 7030, 3, 125.00, 6038, NULL, NULL, '2026-02-12 12:57:19'),

(9024, 7001, 5, 30.00, 6038, 9000, NULL, '2026-02-12 13:11:20'),

(9025, 7018, 2, 58.00, 6038, NULL, NULL, '2026-02-12 16:47:21'),

(9026, 7005, 2, 85.00, 6038, NULL, NULL, '2026-02-12 12:47:22'),

(9027, 7011, 2, 180.00, 6038, NULL, NULL, '2026-02-12 13:13:23'),

(9028, 7030, 2, 125.00, 6038, NULL, NULL, '2026-02-12 12:53:24'),

(9029, 7023, 2, 470.00, 6038, NULL, NULL, '2026-02-12 18:22:25'),

(9030, 7020, 2, 105.00, 6038, NULL, NULL, '2026-02-12 10:07:26'),

(9031, 7022, 1, 260.00, 6038, NULL, NULL, '2026-02-12 16:39:27'),

(9032, 7006, 1, 110.00, 6038, NULL, NULL, '2026-02-12 17:02:28'),

(9033, 7001, 4, 30.00, 6038, 9000, NULL, '2026-02-12 14:39:29'),

(9034, 7000, 3, 40.00, 6038, 9000, NULL, '2026-02-12 16:57:30'),

(9035, 7002, 2, 35.00, 6039, 9000, NULL, '2026-02-13 17:27:00'),

(9036, 7027, 4, 3100.00, 6039, NULL, NULL, '2026-02-13 12:09:01'),

(9037, 7026, 2, 8200.00, 6039, 9016, NULL, '2026-02-13 16:51:02'),

(9038, 7014, 1, 42.00, 6039, NULL, NULL, '2026-02-13 11:26:03'),

(9039, 7020, 4, 105.00, 6039, NULL, NULL, '2026-02-13 11:57:04'),

(9040, 7012, 5, 8500.00, 6039, NULL, NULL, '2026-02-13 17:46:05'),

(9041, 7026, 3, 8200.00, 6039, 9016, NULL, '2026-02-13 16:19:06'),

(9042, 7021, 3, 52.00, 6039, NULL, NULL, '2026-02-13 17:54:07'),

(9043, 7004, 5, 60.00, 6039, 9001, NULL, '2026-02-13 09:25:08'),

(9044, 7027, 1, 3100.00, 6039, NULL, NULL, '2026-02-13 11:03:09'),

(9045, 7009, 2, 480.00, 6039, NULL, NULL, '2026-02-13 13:30:10'),

(9046, 7005, 1, 85.00, 6039, NULL, NULL, '2026-02-13 16:47:11'),

(9047, 7010, 3, 420.00, 6039, NULL, NULL, '2026-02-13 13:23:12'),

(9048, 7024, 3, 415.00, 6039, 9015, NULL, '2026-02-13 17:35:13'),

(9049, 7001, 3, 30.00, 6039, 9000, NULL, '2026-02-13 14:01:14'),

(9050, 7035, 4, 185.00, 6039, NULL, NULL, '2026-02-13 10:22:15'),

(9051, 7023, 5, 470.00, 6039, NULL, NULL, '2026-02-13 12:36:16'),

(9052, 7000, 5, 40.00, 6039, 9000, NULL, '2026-02-13 17:11:17'),

(9053, 7027, 3, 3100.00, 6039, NULL, NULL, '2026-02-13 14:20:18'),

(9054, 7017, 5, 115.00, 6039, NULL, NULL, '2026-02-13 16:49:19'),

(9055, 7022, 4, 260.00, 6039, NULL, NULL, '2026-02-13 10:24:20'),

(9056, 7018, 5, 58.00, 6039, NULL, NULL, '2026-02-13 13:29:21'),

(9057, 7021, 2, 52.00, 6039, NULL, NULL, '2026-02-13 11:40:22'),

(9058, 7003, 3, 120.00, 6039, 9001, NULL, '2026-02-13 15:40:23'),

(9059, 7009, 2, 480.00, 6040, NULL, NULL, '2026-02-14 17:53:00'),

(9060, 7028, 2, 52000.00, 6040, NULL, NULL, '2026-02-14 09:02:01'),

(9061, 7029, 3, 12000.00, 6040, NULL, NULL, '2026-02-14 14:55:02'),

(9062, 7026, 4, 8200.00, 6040, 9016, NULL, '2026-02-14 16:55:03'),

(9063, 7028, 5, 52000.00, 6040, NULL, NULL, '2026-02-14 13:35:04'),

(9064, 7004, 4, 60.00, 6040, 9001, NULL, '2026-02-14 11:44:05'),

(9065, 7020, 5, 105.00, 6040, NULL, NULL, '2026-02-14 11:37:06'),

(9066, 7007, 5, 55.00, 6040, NULL, NULL, '2026-02-14 16:40:07'),

(9067, 7031, 5, 90.00, 6040, NULL, NULL, '2026-02-14 15:33:08'),

(9068, 7003, 5, 120.00, 6040, 9001, NULL, '2026-02-14 13:58:09'),

(9069, 7028, 3, 52000.00, 6040, NULL, NULL, '2026-02-14 16:34:10'),

(9070, 7010, 2, 420.00, 6040, NULL, NULL, '2026-02-14 10:28:11'),

(9071, 7017, 3, 115.00, 6040, NULL, NULL, '2026-02-14 14:26:12'),

(9072, 7034, 3, 45.00, 6040, NULL, NULL, '2026-02-14 11:19:13'),

(9073, 7016, 1, 33.00, 6040, 9004, NULL, '2026-02-14 09:33:14'),

(9074, 7016, 2, 33.00, 6040, 9004, NULL, '2026-02-14 14:18:15'),

(9075, 7002, 4, 35.00, 6040, 9000, NULL, '2026-02-14 17:00:16'),

(9076, 7011, 4, 180.00, 6040, NULL, NULL, '2026-02-14 16:19:17'),

(9077, 7018, 1, 58.00, 6040, NULL, NULL, '2026-02-14 15:51:18'),

(9078, 7000, 3, 40.00, 6040, 9000, NULL, '2026-02-14 18:14:19'),

(9079, 7002, 1, 35.00, 6040, 9000, NULL, '2026-02-14 17:23:20'),

(9080, 7012, 2, 8500.00, 6040, NULL, NULL, '2026-02-14 15:56:21'),

(9081, 7008, 5, 250.00, 6040, NULL, NULL, '2026-02-14 15:25:22'),

(9082, 7020, 1, 105.00, 6041, NULL, NULL, '2026-02-15 12:29:00'),

(9083, 7028, 1, 52000.00, 6041, NULL, NULL, '2026-02-15 17:42:01'),

(9084, 7012, 2, 8500.00, 6041, NULL, NULL, '2026-02-15 16:24:02'),

(9085, 7010, 3, 420.00, 6041, NULL, NULL, '2026-02-15 14:10:03'),

(9086, 7006, 1, 110.00, 6041, NULL, NULL, '2026-02-15 17:33:04'),

(9087, 7024, 1, 415.00, 6041, 9015, NULL, '2026-02-15 13:30:05'),

(9088, 7010, 3, 420.00, 6041, NULL, NULL, '2026-02-15 12:23:06'),

(9089, 7003, 1, 120.00, 6041, 9001, NULL, '2026-02-15 12:07:07'),

(9090, 7011, 2, 180.00, 6041, NULL, NULL, '2026-02-15 15:20:08'),

(9091, 7012, 1, 8500.00, 6041, NULL, NULL, '2026-02-15 11:50:09'),

(9092, 7003, 3, 120.00, 6041, 9001, NULL, '2026-02-15 18:07:10'),

(9093, 7023, 4, 470.00, 6041, NULL, NULL, '2026-02-15 12:00:11'),

(9094, 7024, 1, 415.00, 6041, 9015, NULL, '2026-02-15 18:50:12'),

(9095, 7023, 4, 470.00, 6041, NULL, NULL, '2026-02-15 18:09:13'),

(9096, 7023, 3, 470.00, 6041, NULL, NULL, '2026-02-15 10:15:14'),

(9097, 7017, 2, 115.00, 6041, NULL, NULL, '2026-02-15 16:05:15'),

(9098, 7027, 5, 3100.00, 6041, NULL, NULL, '2026-02-15 14:59:16'),

(9099, 7005, 1, 85.00, 6041, NULL, NULL, '2026-02-15 09:22:17'),

(9100, 7001, 2, 30.00, 6041, 9000, NULL, '2026-02-15 17:50:18'),

(9101, 7002, 1, 35.00, 6041, 9000, NULL, '2026-02-15 11:31:19'),

(9102, 7028, 2, 52000.00, 6041, NULL, NULL, '2026-02-15 14:35:20'),

(9103, 7003, 3, 120.00, 6041, 9001, NULL, '2026-02-15 16:46:21'),

(9104, 7010, 2, 420.00, 6041, NULL, NULL, '2026-02-15 09:44:22'),

(9105, 7030, 4, 125.00, 6041, NULL, NULL, '2026-02-15 14:46:23'),

(9106, 7009, 2, 480.00, 6041, NULL, NULL, '2026-02-15 13:57:24'),

(9107, 7007, 1, 55.00, 6041, NULL, NULL, '2026-02-15 16:45:25'),

(9108, 7012, 4, 8500.00, 6041, NULL, NULL, '2026-02-15 17:18:26'),

(9109, 7031, 5, 90.00, 6041, NULL, NULL, '2026-02-15 16:12:27'),

(9110, 7028, 5, 52000.00, 6041, NULL, NULL, '2026-02-15 11:34:28'),

(9111, 7026, 3, 8200.00, 6041, 9016, NULL, '2026-02-15 14:46:29'),

(9112, 7013, 4, 3200.00, 6041, NULL, NULL, '2026-02-15 13:55:30'),

(9113, 7013, 2, 3200.00, 6042, NULL, NULL, '2026-02-16 18:45:00'),

(9114, 7023, 1, 470.00, 6042, NULL, NULL, '2026-02-16 09:59:01'),

(9115, 7015, 2, 28.00, 6042, NULL, NULL, '2026-02-16 16:59:02'),

(9116, 7012, 1, 8500.00, 6042, NULL, NULL, '2026-02-16 16:51:03'),

(9117, 7027, 1, 3100.00, 6042, NULL, NULL, '2026-02-16 14:35:04'),

(9118, 7032, 4, 58.00, 6042, NULL, NULL, '2026-02-16 14:50:05'),

(9119, 7029, 1, 12000.00, 6042, NULL, NULL, '2026-02-16 18:17:06'),

(9120, 7006, 5, 110.00, 6042, NULL, NULL, '2026-02-16 09:46:07'),

(9121, 7030, 1, 125.00, 6042, NULL, NULL, '2026-02-16 13:04:08'),

(9122, 7023, 2, 470.00, 6042, NULL, NULL, '2026-02-16 17:06:09'),

(9123, 7004, 1, 60.00, 6042, 9001, NULL, '2026-02-16 12:34:10'),

(9124, 7035, 4, 185.00, 6042, NULL, NULL, '2026-02-16 12:12:11'),

(9125, 7014, 5, 42.00, 6042, NULL, NULL, '2026-02-16 12:36:12'),

(9126, 7016, 2, 33.00, 6042, 9004, NULL, '2026-02-16 17:47:13'),

(9127, 7017, 5, 115.00, 6042, NULL, NULL, '2026-02-16 15:47:14'),

(9128, 7004, 1, 60.00, 6042, 9001, NULL, '2026-02-16 18:22:15'),

(9129, 7009, 4, 480.00, 6042, NULL, NULL, '2026-02-16 15:56:16'),

(9130, 7024, 1, 415.00, 6042, 9015, NULL, '2026-02-16 11:50:17'),

(9131, 7003, 2, 120.00, 6042, 9001, NULL, '2026-02-16 17:25:18'),

(9132, 7003, 5, 120.00, 6042, 9001, NULL, '2026-02-16 14:42:19'),

(9133, 7024, 2, 415.00, 6042, 9015, NULL, '2026-02-16 17:38:20'),

(9134, 7010, 4, 420.00, 6042, NULL, NULL, '2026-02-16 14:57:21'),

(9135, 7004, 3, 60.00, 6042, 9001, NULL, '2026-02-16 17:20:22'),

(9136, 7005, 3, 85.00, 6043, NULL, NULL, '2026-02-17 15:26:00'),

(9137, 7013, 1, 3200.00, 6043, NULL, NULL, '2026-02-17 12:47:01'),

(9138, 7031, 5, 90.00, 6043, NULL, NULL, '2026-02-17 09:40:02'),

(9139, 7020, 4, 105.00, 6043, NULL, NULL, '2026-02-17 09:19:03'),

(9140, 7004, 5, 60.00, 6043, 9001, NULL, '2026-02-17 09:20:04'),

(9141, 7021, 5, 52.00, 6043, NULL, NULL, '2026-02-17 18:09:05'),

(9142, 7013, 3, 3200.00, 6043, NULL, NULL, '2026-02-17 17:44:06'),

(9143, 7003, 2, 120.00, 6043, 9001, NULL, '2026-02-17 11:03:07'),

(9144, 7001, 4, 30.00, 6043, 9000, NULL, '2026-02-17 16:48:08'),

(9145, 7016, 5, 33.00, 6043, 9004, NULL, '2026-02-17 18:32:09'),

(9146, 7021, 1, 52.00, 6043, NULL, NULL, '2026-02-17 12:27:10'),

(9147, 7031, 3, 90.00, 6043, NULL, NULL, '2026-02-17 15:09:11'),

(9148, 7008, 2, 250.00, 6043, NULL, NULL, '2026-02-17 14:05:12'),

(9149, 7022, 4, 260.00, 6043, NULL, NULL, '2026-02-17 18:47:13'),

(9150, 7033, 1, 270.00, 6043, NULL, NULL, '2026-02-17 17:25:14'),

(9151, 7024, 3, 415.00, 6043, 9015, NULL, '2026-02-17 10:25:15'),

(9152, 7035, 5, 185.00, 6043, NULL, NULL, '2026-02-17 15:49:16'),

(9153, 7017, 2, 115.00, 6043, NULL, NULL, '2026-02-17 11:30:17'),

(9154, 7012, 5, 8500.00, 6043, NULL, NULL, '2026-02-17 12:31:18'),

(9155, 7026, 4, 8200.00, 6043, 9016, NULL, '2026-02-17 18:12:19'),

(9156, 7027, 5, 3100.00, 6043, NULL, NULL, '2026-02-17 18:47:20'),

(9157, 7035, 5, 185.00, 6043, NULL, NULL, '2026-02-17 12:15:21'),

(9158, 7014, 1, 42.00, 6043, NULL, NULL, '2026-02-17 13:49:22'),

(9159, 7004, 4, 60.00, 6043, 9001, NULL, '2026-02-17 14:43:23'),

(9160, 7018, 5, 58.00, 6043, NULL, NULL, '2026-02-17 10:07:24'),

(9161, 7034, 4, 45.00, 6043, NULL, NULL, '2026-02-17 15:23:25'),

(9162, 7009, 3, 480.00, 6043, NULL, NULL, '2026-02-17 12:20:26'),

(9163, 7002, 3, 35.00, 6043, 9000, NULL, '2026-02-17 18:41:27'),

(9164, 7011, 1, 180.00, 6043, NULL, NULL, '2026-02-17 13:10:28'),

(9165, 7006, 3, 110.00, 6043, NULL, NULL, '2026-02-17 18:52:29'),

(9166, 7028, 4, 52000.00, 6043, NULL, NULL, '2026-02-17 18:09:30'),

(9167, 7010, 2, 420.00, 6044, NULL, NULL, '2026-02-18 15:32:00'),

(9168, 7008, 1, 250.00, 6044, NULL, NULL, '2026-02-18 14:31:01'),

(9169, 7024, 5, 415.00, 6044, 9015, NULL, '2026-02-18 17:05:02'),

(9170, 7024, 2, 415.00, 6044, 9015, NULL, '2026-02-18 12:32:03'),

(9171, 7018, 4, 58.00, 6044, NULL, NULL, '2026-02-18 17:59:04'),

(9172, 7027, 1, 3100.00, 6044, NULL, NULL, '2026-02-18 09:15:05'),

(9173, 7010, 5, 420.00, 6044, NULL, NULL, '2026-02-18 13:21:06'),

(9174, 7012, 4, 8500.00, 6044, NULL, NULL, '2026-02-18 15:47:07'),

(9175, 7000, 2, 40.00, 6044, 9000, NULL, '2026-02-18 09:22:08'),

(9176, 7008, 3, 250.00, 6044, NULL, NULL, '2026-02-18 14:40:09'),

(9177, 7005, 3, 85.00, 6044, NULL, NULL, '2026-02-18 12:32:10'),

(9178, 7005, 3, 85.00, 6044, NULL, NULL, '2026-02-18 09:40:11'),

(9179, 7005, 3, 85.00, 6044, NULL, NULL, '2026-02-18 15:56:12'),

(9180, 7026, 1, 8200.00, 6044, 9016, NULL, '2026-02-18 17:17:13'),

(9181, 7001, 2, 30.00, 6044, 9000, NULL, '2026-02-18 11:21:14'),

(9182, 7019, 4, 88.00, 6044, NULL, NULL, '2026-02-18 11:05:15'),

(9183, 7026, 4, 8200.00, 6044, 9016, NULL, '2026-02-18 17:43:16'),

(9184, 7030, 5, 125.00, 6044, NULL, NULL, '2026-02-18 12:26:17'),

(9185, 7027, 2, 3100.00, 6044, NULL, NULL, '2026-02-18 18:09:18'),

(9186, 7000, 4, 40.00, 6044, 9000, NULL, '2026-02-18 13:58:19'),

(9187, 7032, 5, 58.00, 6044, NULL, NULL, '2026-02-18 14:28:20'),

(9188, 7002, 5, 35.00, 6044, 9000, NULL, '2026-02-18 11:13:21'),

(9189, 7021, 2, 52.00, 6044, NULL, NULL, '2026-02-18 18:34:22'),

(9190, 7028, 2, 52000.00, 6044, NULL, NULL, '2026-02-18 11:19:23'),

(9191, 7020, 5, 105.00, 6044, NULL, NULL, '2026-02-18 11:27:24'),

(9192, 7032, 3, 58.00, 6045, NULL, NULL, '2026-02-19 15:14:00'),

(9193, 7000, 2, 40.00, 6045, 9000, NULL, '2026-02-19 12:04:01'),

(9194, 7029, 2, 12000.00, 6045, NULL, NULL, '2026-02-19 16:55:02'),

(9195, 7023, 5, 470.00, 6045, NULL, NULL, '2026-02-19 16:44:03'),

(9196, 7034, 3, 45.00, 6045, NULL, NULL, '2026-02-19 16:56:04'),

(9197, 7033, 2, 270.00, 6045, NULL, NULL, '2026-02-19 15:25:05'),

(9198, 7004, 1, 60.00, 6045, 9001, NULL, '2026-02-19 18:47:06'),

(9199, 7034, 4, 45.00, 6045, NULL, NULL, '2026-02-19 14:25:07'),

(9200, 7017, 5, 115.00, 6045, NULL, NULL, '2026-02-19 18:38:08'),

(9201, 7021, 5, 52.00, 6045, NULL, NULL, '2026-02-19 17:41:09'),

(9202, 7016, 1, 33.00, 6045, 9004, NULL, '2026-02-19 17:06:10'),

(9203, 7010, 4, 420.00, 6045, NULL, NULL, '2026-02-19 16:52:11'),

(9204, 7026, 1, 8200.00, 6045, 9016, NULL, '2026-02-19 12:33:12'),

(9205, 7017, 5, 115.00, 6045, NULL, NULL, '2026-02-19 15:47:13'),

(9206, 7029, 1, 12000.00, 6045, NULL, NULL, '2026-02-19 17:24:14'),

(9207, 7007, 5, 55.00, 6045, NULL, NULL, '2026-02-19 09:12:15'),

(9208, 7002, 3, 35.00, 6045, 9000, NULL, '2026-02-19 16:25:16'),

(9209, 7012, 3, 8500.00, 6045, NULL, NULL, '2026-02-19 13:29:17'),

(9210, 7026, 2, 8200.00, 6045, 9016, NULL, '2026-02-19 15:18:18'),

(9211, 7018, 5, 58.00, 6045, NULL, NULL, '2026-02-19 09:44:19'),

(9212, 7002, 5, 35.00, 6045, 9000, NULL, '2026-02-19 11:29:20'),

(9213, 7012, 4, 8500.00, 6045, NULL, NULL, '2026-02-19 10:46:21'),

(9214, 7011, 5, 180.00, 6045, NULL, NULL, '2026-02-19 10:11:22'),

(9215, 7024, 5, 415.00, 6045, 9015, NULL, '2026-02-19 17:08:23'),

(9216, 7027, 4, 3100.00, 6046, NULL, NULL, '2026-02-20 15:28:00'),

(9217, 7009, 1, 480.00, 6046, NULL, NULL, '2026-02-20 18:38:01'),

(9218, 7026, 1, 8200.00, 6046, 9016, NULL, '2026-02-20 12:56:02'),

(9219, 7028, 5, 52000.00, 6046, NULL, NULL, '2026-02-20 13:39:03'),

(9220, 7032, 5, 58.00, 6046, NULL, NULL, '2026-02-20 12:03:04'),

(9221, 7023, 2, 470.00, 6046, NULL, NULL, '2026-02-20 11:03:05'),

(9222, 7009, 3, 480.00, 6046, NULL, NULL, '2026-02-20 09:09:06'),

(9223, 7007, 1, 55.00, 6046, NULL, NULL, '2026-02-20 18:53:07'),

(9224, 7006, 5, 110.00, 6046, NULL, NULL, '2026-02-20 13:21:08'),

(9225, 7028, 1, 52000.00, 6046, NULL, NULL, '2026-02-20 09:06:09'),

(9226, 7016, 4, 33.00, 6046, 9004, NULL, '2026-02-20 11:10:10'),

(9227, 7027, 3, 3100.00, 6046, NULL, NULL, '2026-02-20 18:42:11'),

(9228, 7035, 5, 185.00, 6046, NULL, NULL, '2026-02-20 18:50:12'),

(9229, 7027, 5, 3100.00, 6046, NULL, NULL, '2026-02-20 11:29:13'),

(9230, 7021, 5, 52.00, 6046, NULL, NULL, '2026-02-20 14:59:14'),

(9231, 7000, 1, 40.00, 6046, 9000, NULL, '2026-02-20 10:49:15'),

(9232, 7002, 3, 35.00, 6046, 9000, NULL, '2026-02-20 14:23:16'),

(9233, 7026, 4, 8200.00, 6046, 9016, NULL, '2026-02-20 10:48:17'),

(9234, 7026, 4, 8200.00, 6046, 9016, NULL, '2026-02-20 17:04:18'),

(9235, 7000, 3, 40.00, 6046, 9000, NULL, '2026-02-20 16:08:19'),

(9236, 7009, 1, 480.00, 6046, NULL, NULL, '2026-02-20 13:21:20'),

(9237, 7007, 5, 55.00, 6046, NULL, NULL, '2026-02-20 15:33:21'),

(9238, 7014, 2, 42.00, 6046, NULL, NULL, '2026-02-20 12:39:22'),

(9239, 7009, 1, 480.00, 6046, NULL, NULL, '2026-02-20 10:36:23'),

(9240, 7023, 5, 470.00, 6046, NULL, NULL, '2026-02-20 10:30:24'),

(9241, 7003, 5, 120.00, 6046, 9001, NULL, '2026-02-20 13:27:25'),

(9242, 7009, 5, 480.00, 6046, NULL, NULL, '2026-02-20 14:16:26'),

(9243, 7032, 5, 58.00, 6046, NULL, NULL, '2026-02-20 18:39:27'),

(9244, 7014, 3, 42.00, 6047, NULL, NULL, '2026-02-21 10:09:00'),

(9245, 7024, 3, 415.00, 6047, 9015, NULL, '2026-02-21 09:21:01'),

(9246, 7003, 4, 120.00, 6047, 9001, NULL, '2026-02-21 17:53:02'),

(9247, 7027, 2, 3100.00, 6047, NULL, NULL, '2026-02-21 18:38:03'),

(9248, 7010, 4, 420.00, 6047, NULL, NULL, '2026-02-21 11:38:04'),

(9249, 7023, 1, 470.00, 6047, NULL, NULL, '2026-02-21 13:45:05'),

(9250, 7019, 3, 88.00, 6047, NULL, NULL, '2026-02-21 09:17:06'),

(9251, 7014, 4, 42.00, 6047, NULL, NULL, '2026-02-21 10:31:07'),

(9252, 7030, 2, 125.00, 6047, NULL, NULL, '2026-02-21 14:28:08'),

(9253, 7008, 3, 250.00, 6047, NULL, NULL, '2026-02-21 12:33:09'),

(9254, 7021, 3, 52.00, 6047, NULL, NULL, '2026-02-21 11:07:10'),

(9255, 7028, 3, 52000.00, 6047, NULL, NULL, '2026-02-21 09:49:11'),

(9256, 7017, 2, 115.00, 6047, NULL, NULL, '2026-02-21 10:28:12'),

(9257, 7010, 5, 420.00, 6047, NULL, NULL, '2026-02-21 09:51:13'),

(9258, 7001, 4, 30.00, 6047, 9000, NULL, '2026-02-21 17:09:14'),

(9259, 7021, 2, 52.00, 6047, NULL, NULL, '2026-02-21 14:59:15'),

(9260, 7017, 4, 115.00, 6047, NULL, NULL, '2026-02-21 17:19:16'),

(9261, 7023, 3, 470.00, 6047, NULL, NULL, '2026-02-21 11:49:17'),

(9262, 7013, 1, 3200.00, 6047, NULL, NULL, '2026-02-21 17:43:18'),

(9263, 7026, 2, 8200.00, 6047, 9016, NULL, '2026-02-21 12:46:19'),

(9264, 7016, 1, 33.00, 6047, 9004, NULL, '2026-02-21 16:24:20'),

(9265, 7006, 5, 110.00, 6047, NULL, NULL, '2026-02-21 10:00:21'),

(9266, 7006, 3, 110.00, 6047, NULL, NULL, '2026-02-21 09:43:22'),

(9267, 7012, 5, 8500.00, 6047, NULL, NULL, '2026-02-21 10:21:23'),

(9268, 7029, 4, 12000.00, 6047, NULL, NULL, '2026-02-21 09:06:24'),

(9269, 7030, 5, 125.00, 6047, NULL, NULL, '2026-02-21 13:01:25'),

(9270, 7002, 5, 35.00, 6047, 9000, NULL, '2026-02-21 13:40:26'),

(9271, 7001, 2, 30.00, 6047, 9000, NULL, '2026-02-21 14:12:27'),

(9272, 7008, 2, 250.00, 6047, NULL, NULL, '2026-02-21 13:17:28'),

(9273, 7003, 5, 120.00, 6047, 9001, NULL, '2026-02-21 14:49:29'),

(9274, 7000, 2, 40.00, 6048, 9000, NULL, '2026-02-22 11:55:00'),

(9275, 7005, 5, 85.00, 6048, NULL, NULL, '2026-02-22 13:58:01'),

(9276, 7034, 3, 45.00, 6048, NULL, NULL, '2026-02-22 15:11:02'),

(9277, 7004, 3, 60.00, 6048, 9001, NULL, '2026-02-22 14:29:03'),

(9278, 7033, 4, 270.00, 6048, NULL, NULL, '2026-02-22 09:04:04'),

(9279, 7004, 4, 60.00, 6048, 9001, NULL, '2026-02-22 10:22:05'),

(9280, 7001, 4, 30.00, 6048, 9000, NULL, '2026-02-22 16:54:06'),

(9281, 7032, 2, 58.00, 6048, NULL, NULL, '2026-02-22 13:49:07'),

(9282, 7000, 3, 40.00, 6048, 9000, NULL, '2026-02-22 18:36:08'),

(9283, 7006, 2, 110.00, 6048, NULL, NULL, '2026-02-22 17:06:09'),

(9284, 7006, 4, 110.00, 6048, NULL, NULL, '2026-02-22 10:20:10'),

(9285, 7002, 5, 35.00, 6048, 9000, NULL, '2026-02-22 10:50:11'),

(9286, 7032, 3, 58.00, 6048, NULL, NULL, '2026-02-22 17:29:12'),

(9287, 7013, 4, 3200.00, 6048, NULL, NULL, '2026-02-22 18:26:13'),

(9288, 7015, 2, 28.00, 6048, NULL, NULL, '2026-02-22 18:15:14'),

(9289, 7026, 5, 8200.00, 6048, 9016, NULL, '2026-02-22 11:30:15'),

(9290, 7004, 4, 60.00, 6048, 9001, NULL, '2026-02-22 10:21:16'),

(9291, 7022, 2, 260.00, 6048, NULL, NULL, '2026-02-22 18:27:17'),

(9292, 7030, 4, 125.00, 6048, NULL, NULL, '2026-02-22 18:50:18'),

(9293, 7009, 3, 480.00, 6048, NULL, NULL, '2026-02-22 17:44:19'),

(9294, 7015, 2, 28.00, 6048, NULL, NULL, '2026-02-22 11:42:20'),

(9295, 7021, 1, 52.00, 6048, NULL, NULL, '2026-02-22 18:53:21'),

(9296, 7027, 4, 3100.00, 6048, NULL, NULL, '2026-02-22 10:37:22'),

(9297, 7007, 5, 55.00, 6048, NULL, NULL, '2026-02-22 16:20:23'),

(9298, 7021, 4, 52.00, 6049, NULL, NULL, '2026-02-23 15:27:00'),

(9299, 7005, 5, 85.00, 6049, NULL, NULL, '2026-02-23 12:42:01'),

(9300, 7003, 2, 120.00, 6049, 9001, NULL, '2026-02-23 16:08:02'),

(9301, 7034, 2, 45.00, 6049, NULL, NULL, '2026-02-23 17:24:03'),

(9302, 7023, 3, 470.00, 6049, NULL, NULL, '2026-02-23 15:09:04'),

(9303, 7030, 3, 125.00, 6049, NULL, NULL, '2026-02-23 11:08:05'),

(9304, 7027, 1, 3100.00, 6049, NULL, NULL, '2026-02-23 10:41:06'),

(9305, 7003, 1, 120.00, 6049, 9001, NULL, '2026-02-23 11:46:07'),

(9306, 7000, 4, 40.00, 6049, 9000, NULL, '2026-02-23 15:08:08'),

(9307, 7009, 1, 480.00, 6049, NULL, NULL, '2026-02-23 11:41:09'),

(9308, 7010, 4, 420.00, 6049, NULL, NULL, '2026-02-23 16:57:10'),

(9309, 7013, 5, 3200.00, 6049, NULL, NULL, '2026-02-23 15:39:11'),

(9310, 7024, 2, 415.00, 6049, 9015, NULL, '2026-02-23 16:32:12'),

(9311, 7025, 4, 175.00, 6049, NULL, NULL, '2026-02-23 17:52:13'),

(9312, 7020, 4, 105.00, 6049, NULL, NULL, '2026-02-23 15:22:14'),

(9313, 7033, 2, 270.00, 6049, NULL, NULL, '2026-02-23 11:27:15'),

(9314, 7013, 5, 3200.00, 6049, NULL, NULL, '2026-02-23 09:36:16'),

(9315, 7018, 4, 58.00, 6049, NULL, NULL, '2026-02-23 12:45:17'),

(9316, 7026, 5, 8200.00, 6049, 9016, NULL, '2026-02-23 13:26:18'),

(9317, 7007, 5, 55.00, 6049, NULL, NULL, '2026-02-23 18:23:19'),

(9318, 7024, 1, 415.00, 6049, 9015, NULL, '2026-02-23 09:36:20'),

(9319, 7033, 4, 270.00, 6049, NULL, NULL, '2026-02-23 14:07:21'),

(9320, 7009, 5, 480.00, 6049, NULL, NULL, '2026-02-23 16:44:22'),

(9321, 7022, 1, 260.00, 6049, NULL, NULL, '2026-02-23 11:46:23'),

(9322, 7001, 5, 30.00, 6049, 9000, NULL, '2026-02-23 13:29:24'),

(9323, 7015, 5, 28.00, 6049, NULL, NULL, '2026-02-23 10:33:25'),

(9324, 7000, 5, 40.00, 6049, 9000, NULL, '2026-02-23 10:15:26'),

(9325, 7032, 4, 58.00, 6049, NULL, NULL, '2026-02-23 10:43:27'),

(9326, 7023, 2, 470.00, 6050, NULL, NULL, '2026-02-24 12:36:00'),

(9327, 7007, 3, 55.00, 6050, NULL, NULL, '2026-02-24 09:41:01'),

(9328, 7028, 3, 52000.00, 6050, NULL, NULL, '2026-02-24 10:03:02'),

(9329, 7013, 2, 3200.00, 6050, NULL, NULL, '2026-02-24 16:25:03'),

(9330, 7035, 4, 185.00, 6050, NULL, NULL, '2026-02-24 13:30:04'),

(9331, 7008, 5, 250.00, 6050, NULL, NULL, '2026-02-24 12:24:05'),

(9332, 7016, 4, 33.00, 6050, 9004, NULL, '2026-02-24 16:16:06'),

(9333, 7019, 2, 88.00, 6050, NULL, NULL, '2026-02-24 17:55:07'),

(9334, 7030, 4, 125.00, 6050, NULL, NULL, '2026-02-24 09:18:08'),

(9335, 7024, 4, 415.00, 6050, 9015, NULL, '2026-02-24 15:43:09'),

(9336, 7002, 3, 35.00, 6050, 9000, NULL, '2026-02-24 17:43:10'),

(9337, 7006, 1, 110.00, 6050, NULL, NULL, '2026-02-24 10:58:11'),

(9338, 7032, 5, 58.00, 6050, NULL, NULL, '2026-02-24 14:54:12'),

(9339, 7020, 4, 105.00, 6050, NULL, NULL, '2026-02-24 18:58:13'),

(9340, 7033, 3, 270.00, 6050, NULL, NULL, '2026-02-24 14:17:14'),

(9341, 7012, 3, 8500.00, 6050, NULL, NULL, '2026-02-24 10:16:15'),

(9342, 7021, 5, 52.00, 6050, NULL, NULL, '2026-02-24 15:29:16'),

(9343, 7003, 2, 120.00, 6050, 9001, NULL, '2026-02-24 18:49:17'),

(9344, 7034, 2, 45.00, 6050, NULL, NULL, '2026-02-24 17:21:18'),

(9345, 7031, 2, 90.00, 6050, NULL, NULL, '2026-02-24 14:35:19'),

(9346, 7005, 1, 85.00, 6050, NULL, NULL, '2026-02-24 09:53:20'),

(9347, 7028, 1, 52000.00, 6050, NULL, NULL, '2026-02-24 09:26:21'),

(9348, 7030, 1, 125.00, 6050, NULL, NULL, '2026-02-24 17:06:22'),

(9349, 7004, 4, 60.00, 6050, 9001, NULL, '2026-02-24 14:14:23'),

(9350, 7012, 3, 8500.00, 6050, NULL, NULL, '2026-02-24 13:12:24'),

(9351, 7009, 1, 480.00, 6050, NULL, NULL, '2026-02-24 09:39:25'),

(9352, 7003, 1, 120.00, 6050, 9001, NULL, '2026-02-24 09:38:26'),

(9353, 7006, 2, 110.00, 6050, NULL, NULL, '2026-02-24 18:40:27'),

(9354, 7003, 1, 120.00, 6050, 9001, NULL, '2026-02-24 10:05:28'),

(9355, 7013, 5, 3200.00, 6050, NULL, NULL, '2026-02-24 11:24:29'),

(9356, 7000, 5, 40.00, 6050, 9000, NULL, '2026-02-24 11:57:30'),

(9357, 7003, 5, 120.00, 6051, 9001, NULL, '2026-02-25 16:30:00'),

(9358, 7012, 4, 8500.00, 6051, NULL, NULL, '2026-02-25 15:54:01'),

(9359, 7002, 1, 35.00, 6051, 9000, NULL, '2026-02-25 17:14:02'),

(9360, 7011, 1, 180.00, 6051, NULL, NULL, '2026-02-25 15:44:03'),

(9361, 7014, 4, 42.00, 6051, NULL, NULL, '2026-02-25 10:36:04'),

(9362, 7034, 5, 45.00, 6051, NULL, NULL, '2026-02-25 14:21:05'),

(9363, 7015, 3, 28.00, 6051, NULL, NULL, '2026-02-25 15:03:06'),

(9364, 7026, 1, 8200.00, 6051, 9016, NULL, '2026-02-25 14:34:07'),

(9365, 7009, 3, 480.00, 6051, NULL, NULL, '2026-02-25 10:53:08'),

(9366, 7034, 4, 45.00, 6051, NULL, NULL, '2026-02-25 13:41:09'),

(9367, 7029, 2, 12000.00, 6051, NULL, NULL, '2026-02-25 11:35:10'),

(9368, 7007, 1, 55.00, 6051, NULL, NULL, '2026-02-25 15:42:11'),

(9369, 7018, 2, 58.00, 6051, NULL, NULL, '2026-02-25 13:44:12'),

(9370, 7024, 4, 415.00, 6051, 9015, NULL, '2026-02-25 10:40:13'),

(9371, 7003, 3, 120.00, 6051, 9001, NULL, '2026-02-25 16:05:14'),

(9372, 7009, 4, 480.00, 6051, NULL, NULL, '2026-02-25 12:08:15'),

(9373, 7009, 1, 480.00, 6051, NULL, NULL, '2026-02-25 12:01:16'),

(9374, 7019, 5, 88.00, 6051, NULL, NULL, '2026-02-25 12:31:17'),

(9375, 7016, 4, 33.00, 6051, 9004, NULL, '2026-02-25 10:50:18'),

(9376, 7026, 5, 8200.00, 6051, 9016, NULL, '2026-02-25 13:31:19'),

(9377, 7029, 5, 12000.00, 6051, NULL, NULL, '2026-02-25 16:01:20'),

(9378, 7014, 1, 42.00, 6051, NULL, NULL, '2026-02-25 14:03:21'),

(9379, 7019, 3, 88.00, 6051, NULL, NULL, '2026-02-25 09:25:22'),

(9380, 7006, 1, 110.00, 6051, NULL, NULL, '2026-02-25 12:51:23'),

(9381, 7026, 5, 8200.00, 6051, 9016, NULL, '2026-02-25 16:43:24'),

(9382, 7023, 5, 470.00, 6051, NULL, NULL, '2026-02-25 11:47:25'),

(9383, 7009, 5, 480.00, 6052, NULL, NULL, '2026-02-26 11:28:00'),

(9384, 7007, 2, 55.00, 6052, NULL, NULL, '2026-02-26 18:02:01'),

(9385, 7016, 2, 33.00, 6052, 9004, NULL, '2026-02-26 10:50:02'),

(9386, 7022, 5, 260.00, 6052, NULL, NULL, '2026-02-26 15:49:03'),

(9387, 7001, 2, 30.00, 6052, 9000, NULL, '2026-02-26 09:56:04'),

(9388, 7030, 4, 125.00, 6052, NULL, NULL, '2026-02-26 10:00:05'),

(9389, 7030, 1, 125.00, 6052, NULL, NULL, '2026-02-26 11:59:06'),

(9390, 7001, 1, 30.00, 6052, 9000, NULL, '2026-02-26 18:56:07'),

(9391, 7000, 3, 40.00, 6052, 9000, NULL, '2026-02-26 15:44:08'),

(9392, 7016, 4, 33.00, 6052, 9004, NULL, '2026-02-26 11:13:09'),

(9393, 7006, 2, 110.00, 6052, NULL, NULL, '2026-02-26 13:33:10'),

(9394, 7000, 4, 40.00, 6052, 9000, NULL, '2026-02-26 15:15:11'),

(9395, 7011, 2, 180.00, 6052, NULL, NULL, '2026-02-26 18:44:12'),

(9396, 7030, 1, 125.00, 6052, NULL, NULL, '2026-02-26 18:11:13'),

(9397, 7009, 4, 480.00, 6052, NULL, NULL, '2026-02-26 18:05:14'),

(9398, 7030, 3, 125.00, 6052, NULL, NULL, '2026-02-26 14:26:15'),

(9399, 7026, 1, 8200.00, 6052, 9016, NULL, '2026-02-26 17:15:16'),

(9400, 7019, 2, 88.00, 6052, NULL, NULL, '2026-02-26 10:33:17'),

(9401, 7030, 1, 125.00, 6052, NULL, NULL, '2026-02-26 18:23:18'),

(9402, 7003, 5, 120.00, 6052, 9001, NULL, '2026-02-26 17:14:19'),

(9403, 7013, 4, 3200.00, 6052, NULL, NULL, '2026-02-26 12:17:20'),

(9404, 7018, 1, 58.00, 6052, NULL, NULL, '2026-02-26 12:07:21'),

(9405, 7017, 2, 115.00, 6052, NULL, NULL, '2026-02-26 16:31:22'),

(9406, 7006, 4, 110.00, 6053, NULL, NULL, '2026-02-27 12:40:00'),

(9407, 7009, 3, 480.00, 6053, NULL, NULL, '2026-02-27 13:12:01'),

(9408, 7022, 3, 260.00, 6053, NULL, NULL, '2026-02-27 11:02:02'),

(9409, 7026, 5, 8200.00, 6053, 9016, NULL, '2026-02-27 09:17:03'),

(9410, 7011, 2, 180.00, 6053, NULL, NULL, '2026-02-27 10:54:04'),

(9411, 7005, 4, 85.00, 6053, NULL, NULL, '2026-02-27 16:26:05'),

(9412, 7004, 2, 60.00, 6053, 9001, NULL, '2026-02-27 14:14:06'),

(9413, 7011, 3, 180.00, 6053, NULL, NULL, '2026-02-27 18:10:07'),

(9414, 7001, 5, 30.00, 6053, 9000, NULL, '2026-02-27 11:36:08'),

(9415, 7017, 5, 115.00, 6053, NULL, NULL, '2026-02-27 12:05:09'),

(9416, 7000, 4, 40.00, 6053, 9000, NULL, '2026-02-27 17:31:10'),

(9417, 7028, 2, 52000.00, 6053, NULL, NULL, '2026-02-27 18:30:11'),

(9418, 7021, 4, 52.00, 6053, NULL, NULL, '2026-02-27 13:00:12'),

(9419, 7018, 4, 58.00, 6053, NULL, NULL, '2026-02-27 12:15:13'),

(9420, 7002, 3, 35.00, 6053, 9000, NULL, '2026-02-27 15:37:14'),

(9421, 7033, 2, 270.00, 6053, NULL, NULL, '2026-02-27 18:09:15'),

(9422, 7020, 5, 105.00, 6053, NULL, NULL, '2026-02-27 09:26:16'),

(9423, 7003, 1, 120.00, 6053, 9001, NULL, '2026-02-27 09:30:17'),

(9424, 7006, 5, 110.00, 6053, NULL, NULL, '2026-02-27 09:27:18'),

(9425, 7008, 5, 250.00, 6053, NULL, NULL, '2026-02-27 15:30:19'),

(9426, 7002, 1, 35.00, 6053, 9000, NULL, '2026-02-27 16:31:20'),

(9427, 7000, 2, 40.00, 6053, 9000, NULL, '2026-02-27 10:35:21'),

(9428, 7035, 2, 185.00, 6054, NULL, NULL, '2026-02-28 14:15:00'),

(9429, 7000, 5, 40.00, 6054, 9000, NULL, '2026-02-28 10:41:01'),

(9430, 7023, 4, 470.00, 6054, NULL, NULL, '2026-02-28 18:55:02'),

(9431, 7022, 2, 260.00, 6054, NULL, NULL, '2026-02-28 12:20:03'),

(9432, 7016, 3, 33.00, 6054, 9004, NULL, '2026-02-28 13:32:04'),

(9433, 7027, 4, 3100.00, 6054, NULL, NULL, '2026-02-28 13:03:05'),

(9434, 7027, 1, 3100.00, 6054, NULL, NULL, '2026-02-28 14:22:06'),

(9435, 7020, 4, 105.00, 6054, NULL, NULL, '2026-02-28 16:32:07'),

(9436, 7010, 5, 420.00, 6054, NULL, NULL, '2026-02-28 10:30:08'),

(9437, 7004, 5, 60.00, 6054, 9001, NULL, '2026-02-28 17:57:09'),

(9438, 7001, 3, 30.00, 6054, 9000, NULL, '2026-02-28 16:39:10'),

(9439, 7029, 3, 12000.00, 6054, NULL, NULL, '2026-02-28 10:12:11'),

(9440, 7027, 4, 3100.00, 6054, NULL, NULL, '2026-02-28 10:05:12'),

(9441, 7002, 4, 35.00, 6054, 9000, NULL, '2026-02-28 11:18:13'),

(9442, 7032, 1, 58.00, 6054, NULL, NULL, '2026-02-28 10:10:14'),

(9443, 7008, 3, 250.00, 6054, NULL, NULL, '2026-02-28 10:44:15'),

(9444, 7001, 2, 30.00, 6054, 9000, NULL, '2026-02-28 16:09:16'),

(9445, 7018, 2, 58.00, 6054, NULL, NULL, '2026-02-28 17:40:17'),

(9446, 7026, 1, 8200.00, 6054, 9016, NULL, '2026-02-28 13:26:18'),

(9447, 7003, 5, 120.00, 6054, 9001, NULL, '2026-02-28 11:30:19'),

(9448, 7023, 3, 470.00, 6054, NULL, NULL, '2026-02-28 15:28:20'),

(9449, 7005, 1, 85.00, 6054, NULL, NULL, '2026-02-28 13:12:21'),

(9450, 7015, 1, 28.00, 6054, NULL, NULL, '2026-02-28 09:55:22'),

(9451, 7013, 2, 3200.00, 6054, NULL, NULL, '2026-02-28 17:41:23'),

(9452, 7015, 1, 28.00, 6055, NULL, NULL, '2026-03-01 09:25:00'),

(9453, 7013, 4, 3200.00, 6055, NULL, NULL, '2026-03-01 11:29:01'),

(9454, 7003, 3, 120.00, 6055, 9001, NULL, '2026-03-01 11:00:02'),

(9455, 7009, 5, 480.00, 6055, NULL, NULL, '2026-03-01 17:21:03'),

(9456, 7009, 3, 480.00, 6055, NULL, NULL, '2026-03-01 16:57:04'),

(9457, 7020, 3, 105.00, 6055, NULL, NULL, '2026-03-01 18:42:05'),

(9458, 7033, 2, 270.00, 6055, NULL, NULL, '2026-03-01 18:46:06'),

(9459, 7003, 4, 120.00, 6055, 9001, NULL, '2026-03-01 14:44:07'),

(9460, 7013, 1, 3200.00, 6055, NULL, NULL, '2026-03-01 16:57:08'),

(9461, 7009, 1, 480.00, 6055, NULL, NULL, '2026-03-01 11:43:09'),

(9462, 7010, 5, 420.00, 6055, NULL, NULL, '2026-03-01 10:19:10'),

(9463, 7016, 1, 33.00, 6055, 9004, NULL, '2026-03-01 15:39:11'),

(9464, 7012, 2, 8500.00, 6055, NULL, NULL, '2026-03-01 16:22:12'),

(9465, 7034, 1, 45.00, 6055, NULL, NULL, '2026-03-01 14:03:13'),

(9466, 7027, 5, 3100.00, 6055, NULL, NULL, '2026-03-01 12:37:14'),

(9467, 7030, 5, 125.00, 6055, NULL, NULL, '2026-03-01 12:50:15'),

(9468, 7011, 3, 180.00, 6055, NULL, NULL, '2026-03-01 12:01:16'),

(9469, 7033, 1, 270.00, 6055, NULL, NULL, '2026-03-01 17:54:17'),

(9470, 7031, 4, 90.00, 6055, NULL, NULL, '2026-03-01 10:32:18'),

(9471, 7004, 4, 60.00, 6055, 9001, NULL, '2026-03-01 12:31:19'),

(9472, 7023, 3, 470.00, 6055, NULL, NULL, '2026-03-01 18:38:20'),

(9473, 7030, 5, 125.00, 6055, NULL, NULL, '2026-03-01 09:58:21'),

(9474, 7024, 3, 415.00, 6055, 9015, NULL, '2026-03-01 15:09:22'),

(9475, 7016, 4, 33.00, 6055, 9004, NULL, '2026-03-01 14:24:23'),

(9476, 7004, 3, 60.00, 6055, 9001, NULL, '2026-03-01 09:18:24'),

(9477, 7004, 3, 60.00, 6055, 9001, NULL, '2026-03-01 14:19:25'),

(9478, 7033, 1, 270.00, 6056, NULL, NULL, '2026-03-02 13:26:00'),

(9479, 7022, 2, 260.00, 6056, NULL, NULL, '2026-03-02 16:58:01'),

(9480, 7017, 2, 115.00, 6056, NULL, NULL, '2026-03-02 09:07:02'),

(9481, 7026, 3, 8200.00, 6056, 9016, NULL, '2026-03-02 16:04:03'),

(9482, 7006, 5, 110.00, 6056, NULL, NULL, '2026-03-02 14:37:04'),

(9483, 7032, 4, 58.00, 6056, NULL, NULL, '2026-03-02 18:27:05'),

(9484, 7017, 3, 115.00, 6056, NULL, NULL, '2026-03-02 16:44:06'),

(9485, 7016, 1, 33.00, 6056, 9004, NULL, '2026-03-02 14:32:07'),

(9486, 7024, 5, 415.00, 6056, 9015, NULL, '2026-03-02 09:54:08'),

(9487, 7007, 3, 55.00, 6056, NULL, NULL, '2026-03-02 11:37:09'),

(9488, 7033, 1, 270.00, 6056, NULL, NULL, '2026-03-02 11:20:10'),

(9489, 7003, 4, 120.00, 6056, 9001, NULL, '2026-03-02 11:22:11'),

(9490, 7021, 2, 52.00, 6056, NULL, NULL, '2026-03-02 09:17:12'),

(9491, 7029, 3, 12000.00, 6056, NULL, NULL, '2026-03-02 15:40:13'),

(9492, 7019, 3, 88.00, 6056, NULL, NULL, '2026-03-02 09:18:14'),

(9493, 7007, 3, 55.00, 6056, NULL, NULL, '2026-03-02 17:40:15'),

(9494, 7003, 1, 120.00, 6056, 9001, NULL, '2026-03-02 17:12:16'),

(9495, 7035, 2, 185.00, 6056, NULL, NULL, '2026-03-02 10:38:17'),

(9496, 7034, 2, 45.00, 6056, NULL, NULL, '2026-03-02 17:20:18'),

(9497, 7008, 3, 250.00, 6056, NULL, NULL, '2026-03-02 13:17:19'),

(9498, 7010, 3, 420.00, 6056, NULL, NULL, '2026-03-02 10:34:20'),

(9499, 7024, 5, 415.00, 6056, 9015, NULL, '2026-03-02 14:52:21'),

(9500, 7026, 2, 8200.00, 6056, 9016, NULL, '2026-03-02 09:08:22'),

(9501, 7002, 5, 35.00, 6056, 9000, NULL, '2026-03-02 13:23:23'),

(9502, 7027, 4, 3100.00, 6056, NULL, NULL, '2026-03-02 15:21:24'),

(9503, 7026, 5, 8200.00, 6057, 9016, NULL, '2026-03-03 18:03:00'),

(9504, 7005, 4, 85.00, 6057, NULL, NULL, '2026-03-03 10:58:01'),

(9505, 7027, 3, 3100.00, 6057, NULL, NULL, '2026-03-03 09:04:02'),

(9506, 7008, 3, 250.00, 6057, NULL, NULL, '2026-03-03 09:48:03'),

(9507, 7027, 1, 3100.00, 6057, NULL, NULL, '2026-03-03 10:58:04'),

(9508, 7009, 5, 480.00, 6057, NULL, NULL, '2026-03-03 12:37:05'),

(9509, 7008, 2, 250.00, 6057, NULL, NULL, '2026-03-03 11:42:06'),

(9510, 7018, 3, 58.00, 6057, NULL, NULL, '2026-03-03 09:05:07'),

(9511, 7004, 2, 60.00, 6057, 9001, NULL, '2026-03-03 13:37:08'),

(9512, 7017, 3, 115.00, 6057, NULL, NULL, '2026-03-03 14:10:09'),

(9513, 7008, 5, 250.00, 6057, NULL, NULL, '2026-03-03 18:15:10'),

(9514, 7033, 5, 270.00, 6057, NULL, NULL, '2026-03-03 18:04:11'),

(9515, 7014, 1, 42.00, 6057, NULL, NULL, '2026-03-03 18:48:12'),

(9516, 7024, 1, 415.00, 6057, 9015, NULL, '2026-03-03 17:13:13'),

(9517, 7024, 2, 415.00, 6057, 9015, NULL, '2026-03-03 13:10:14'),

(9518, 7024, 5, 415.00, 6057, 9015, NULL, '2026-03-03 09:46:15'),

(9519, 7035, 1, 185.00, 6057, NULL, NULL, '2026-03-03 12:58:16'),

(9520, 7030, 5, 125.00, 6057, NULL, NULL, '2026-03-03 16:23:17'),

(9521, 7035, 5, 185.00, 6057, NULL, NULL, '2026-03-03 11:28:18'),

(9522, 7020, 1, 105.00, 6057, NULL, NULL, '2026-03-03 11:53:19'),

(9523, 7016, 3, 33.00, 6057, 9004, NULL, '2026-03-03 15:27:20'),

(9524, 7016, 2, 33.00, 6057, 9004, NULL, '2026-03-03 17:14:21'),

(9525, 7004, 4, 60.00, 6057, 9001, NULL, '2026-03-03 10:48:22'),

(9526, 7013, 3, 3200.00, 6057, NULL, NULL, '2026-03-03 10:29:23'),

(9527, 7024, 2, 415.00, 6058, 9015, NULL, '2026-03-04 16:06:00'),

(9528, 7007, 1, 55.00, 6058, NULL, NULL, '2026-03-04 13:31:01'),

(9529, 7016, 4, 33.00, 6058, 9004, NULL, '2026-03-04 12:40:02'),

(9530, 7013, 2, 3200.00, 6058, NULL, NULL, '2026-03-04 09:06:03'),

(9531, 7007, 1, 55.00, 6058, NULL, NULL, '2026-03-04 10:31:04'),

(9532, 7019, 1, 88.00, 6058, NULL, NULL, '2026-03-04 11:24:05'),

(9533, 7027, 5, 3100.00, 6058, NULL, NULL, '2026-03-04 14:09:06'),

(9534, 7009, 3, 480.00, 6058, NULL, NULL, '2026-03-04 18:39:07'),

(9535, 7019, 1, 88.00, 6058, NULL, NULL, '2026-03-04 10:42:08'),

(9536, 7010, 5, 420.00, 6058, NULL, NULL, '2026-03-04 16:50:09'),

(9537, 7031, 4, 90.00, 6058, NULL, NULL, '2026-03-04 12:18:10'),

(9538, 7035, 4, 185.00, 6058, NULL, NULL, '2026-03-04 16:32:11'),

(9539, 7025, 3, 175.00, 6058, NULL, NULL, '2026-03-04 17:21:12'),

(9540, 7035, 5, 185.00, 6058, NULL, NULL, '2026-03-04 17:01:13'),

(9541, 7002, 1, 35.00, 6058, 9000, NULL, '2026-03-04 15:56:14'),

(9542, 7006, 1, 110.00, 6058, NULL, NULL, '2026-03-04 15:28:15'),

(9543, 7031, 3, 90.00, 6058, NULL, NULL, '2026-03-04 15:28:16'),

(9544, 7004, 4, 60.00, 6058, 9001, NULL, '2026-03-04 09:02:17'),

(9545, 7022, 2, 260.00, 6058, NULL, NULL, '2026-03-04 17:42:18'),

(9546, 7013, 3, 3200.00, 6058, NULL, NULL, '2026-03-04 11:31:19'),

(9547, 7010, 4, 420.00, 6058, NULL, NULL, '2026-03-04 11:19:20'),

(9548, 7017, 4, 115.00, 6058, NULL, NULL, '2026-03-04 16:48:21'),

(9549, 7018, 1, 58.00, 6058, NULL, NULL, '2026-03-04 18:43:22'),

(9550, 7002, 4, 35.00, 6058, 9000, NULL, '2026-03-04 17:43:23'),

(9551, 7021, 5, 52.00, 6058, NULL, NULL, '2026-03-04 18:30:24'),

(9552, 7004, 4, 60.00, 6058, 9001, NULL, '2026-03-04 17:54:25'),

(9553, 7000, 2, 40.00, 6058, 9000, NULL, '2026-03-04 17:03:26'),

(9554, 7018, 4, 58.00, 6058, NULL, NULL, '2026-03-04 13:31:27'),

(9555, 7000, 5, 40.00, 6058, 9000, NULL, '2026-03-04 15:39:28'),

(9556, 7000, 3, 40.00, 6059, 9000, NULL, '2026-03-05 16:32:00'),

(9557, 7014, 3, 42.00, 6059, NULL, NULL, '2026-03-05 11:39:01'),

(9558, 7024, 3, 415.00, 6059, 9015, NULL, '2026-03-05 14:27:02'),

(9559, 7006, 2, 110.00, 6059, NULL, NULL, '2026-03-05 16:40:03'),

(9560, 7002, 1, 35.00, 6059, 9000, NULL, '2026-03-05 17:13:04'),

(9561, 7014, 3, 42.00, 6059, NULL, NULL, '2026-03-05 13:03:05'),

(9562, 7016, 3, 33.00, 6059, 9004, NULL, '2026-03-05 18:25:06'),

(9563, 7015, 2, 28.00, 6059, NULL, NULL, '2026-03-05 18:47:07'),

(9564, 7025, 1, 175.00, 6059, NULL, NULL, '2026-03-05 18:06:08'),

(9565, 7026, 5, 8200.00, 6059, 9016, NULL, '2026-03-05 14:17:09'),

(9566, 7000, 1, 40.00, 6059, 9000, NULL, '2026-03-05 18:51:10'),

(9567, 7022, 5, 260.00, 6059, NULL, NULL, '2026-03-05 16:27:11'),

(9568, 7014, 2, 42.00, 6059, NULL, NULL, '2026-03-05 14:50:12'),

(9569, 7002, 1, 35.00, 6059, 9000, NULL, '2026-03-05 13:32:13'),

(9570, 7014, 3, 42.00, 6059, NULL, NULL, '2026-03-05 15:42:14'),

(9571, 7000, 5, 40.00, 6059, 9000, NULL, '2026-03-05 14:12:15'),

(9572, 7007, 4, 55.00, 6059, NULL, NULL, '2026-03-05 15:16:16'),

(9573, 7005, 5, 85.00, 6059, NULL, NULL, '2026-03-05 17:29:17'),

(9574, 7033, 5, 270.00, 6059, NULL, NULL, '2026-03-05 11:56:18'),

(9575, 7013, 1, 3200.00, 6059, NULL, NULL, '2026-03-05 17:55:19'),

(9576, 7011, 2, 180.00, 6059, NULL, NULL, '2026-03-05 18:31:20'),

(9577, 7025, 2, 175.00, 6059, NULL, NULL, '2026-03-05 16:17:21'),

(9578, 7033, 2, 270.00, 6060, NULL, NULL, '2026-03-06 10:36:00'),

(9579, 7032, 5, 58.00, 6060, NULL, NULL, '2026-03-06 10:33:01'),

(9580, 7000, 5, 40.00, 6060, 9000, NULL, '2026-03-06 17:16:02'),

(9581, 7001, 4, 30.00, 6060, 9000, NULL, '2026-03-06 10:15:03'),

(9582, 7009, 5, 480.00, 6060, NULL, NULL, '2026-03-06 10:49:04'),

(9583, 7005, 3, 85.00, 6060, NULL, NULL, '2026-03-06 14:53:05'),

(9584, 7024, 5, 415.00, 6060, 9015, NULL, '2026-03-06 15:51:06'),

(9585, 7023, 2, 470.00, 6060, NULL, NULL, '2026-03-06 15:13:07'),

(9586, 7033, 2, 270.00, 6060, NULL, NULL, '2026-03-06 10:11:08'),

(9587, 7012, 2, 8500.00, 6060, NULL, NULL, '2026-03-06 13:28:09'),

(9588, 7019, 4, 88.00, 6060, NULL, NULL, '2026-03-06 13:55:10'),

(9589, 7017, 5, 115.00, 6060, NULL, NULL, '2026-03-06 09:31:11'),

(9590, 7011, 5, 180.00, 6060, NULL, NULL, '2026-03-06 14:44:12'),

(9591, 7009, 1, 480.00, 6060, NULL, NULL, '2026-03-06 14:34:13'),

(9592, 7031, 4, 90.00, 6060, NULL, NULL, '2026-03-06 16:43:14'),

(9593, 7011, 2, 180.00, 6060, NULL, NULL, '2026-03-06 13:56:15'),

(9594, 7013, 2, 3200.00, 6060, NULL, NULL, '2026-03-06 14:30:16'),

(9595, 7013, 3, 3200.00, 6060, NULL, NULL, '2026-03-06 13:01:17'),

(9596, 7016, 5, 33.00, 6060, 9004, NULL, '2026-03-06 09:53:18'),

(9597, 7017, 1, 115.00, 6060, NULL, NULL, '2026-03-06 12:16:19'),

(9598, 7027, 5, 3100.00, 6060, NULL, NULL, '2026-03-06 15:19:20'),

(9599, 7030, 3, 125.00, 6060, NULL, NULL, '2026-03-06 10:34:21'),

(9600, 7035, 2, 185.00, 6060, NULL, NULL, '2026-03-06 16:24:22'),

(9601, 7026, 1, 8200.00, 6060, 9016, NULL, '2026-03-06 15:59:23'),

(9602, 7003, 3, 120.00, 6060, 9001, NULL, '2026-03-06 13:05:24'),

(9603, 7031, 2, 90.00, 6060, NULL, NULL, '2026-03-06 13:13:25'),

(9604, 7001, 2, 30.00, 6060, 9000, NULL, '2026-03-06 16:40:26'),

(9605, 7016, 3, 33.00, 6060, 9004, NULL, '2026-03-06 15:50:27'),

(9606, 7018, 3, 58.00, 6061, NULL, NULL, '2026-03-07 12:05:00'),

(9607, 7024, 4, 415.00, 6061, 9015, NULL, '2026-03-07 14:11:01'),

(9608, 7024, 4, 415.00, 6061, 9015, NULL, '2026-03-07 15:53:02'),

(9609, 7030, 5, 125.00, 6061, NULL, NULL, '2026-03-07 12:01:03'),

(9610, 7026, 1, 8200.00, 6061, 9016, NULL, '2026-03-07 17:41:04'),

(9611, 7028, 5, 52000.00, 6061, NULL, NULL, '2026-03-07 12:58:05'),

(9612, 7006, 1, 110.00, 6061, NULL, NULL, '2026-03-07 16:12:06'),

(9613, 7005, 3, 85.00, 6061, NULL, NULL, '2026-03-07 11:03:07'),

(9614, 7026, 4, 8200.00, 6061, 9016, NULL, '2026-03-07 18:27:08'),

(9615, 7008, 5, 250.00, 6061, NULL, NULL, '2026-03-07 13:09:09'),

(9616, 7023, 1, 470.00, 6061, NULL, NULL, '2026-03-07 14:10:10'),

(9617, 7017, 5, 115.00, 6061, NULL, NULL, '2026-03-07 10:00:11'),

(9618, 7022, 5, 260.00, 6061, NULL, NULL, '2026-03-07 15:49:12'),

(9619, 7014, 4, 42.00, 6061, NULL, NULL, '2026-03-07 16:07:13'),

(9620, 7031, 2, 90.00, 6061, NULL, NULL, '2026-03-07 12:12:14'),

(9621, 7024, 3, 415.00, 6061, 9015, NULL, '2026-03-07 13:47:15'),

(9622, 7016, 4, 33.00, 6061, 9004, NULL, '2026-03-07 15:08:16'),

(9623, 7003, 4, 120.00, 6061, 9001, NULL, '2026-03-07 12:38:17'),

(9624, 7003, 2, 120.00, 6061, 9001, NULL, '2026-03-07 13:46:18'),

(9625, 7023, 2, 470.00, 6061, NULL, NULL, '2026-03-07 15:11:19'),

(9626, 7020, 4, 105.00, 6061, NULL, NULL, '2026-03-07 11:01:20'),

(9627, 7027, 3, 3100.00, 6061, NULL, NULL, '2026-03-07 13:15:21'),

(9628, 7030, 5, 125.00, 6061, NULL, NULL, '2026-03-07 16:58:22'),

(9629, 7022, 3, 260.00, 6062, NULL, NULL, '2026-03-08 16:48:00'),

(9630, 7003, 2, 120.00, 6062, 9001, NULL, '2026-03-08 17:54:01'),

(9631, 7013, 4, 3200.00, 6062, NULL, NULL, '2026-03-08 09:12:02'),

(9632, 7035, 2, 185.00, 6062, NULL, NULL, '2026-03-08 09:14:03'),

(9633, 7012, 2, 8500.00, 6062, NULL, NULL, '2026-03-08 09:30:04'),

(9634, 7015, 3, 28.00, 6062, NULL, NULL, '2026-03-08 11:45:05'),

(9635, 7021, 4, 52.00, 6062, NULL, NULL, '2026-03-08 15:07:06'),

(9636, 7028, 4, 52000.00, 6062, NULL, NULL, '2026-03-08 09:28:07'),

(9637, 7014, 3, 42.00, 6062, NULL, NULL, '2026-03-08 17:31:08'),

(9638, 7016, 4, 33.00, 6062, 9004, NULL, '2026-03-08 16:07:09'),

(9639, 7016, 2, 33.00, 6062, 9004, NULL, '2026-03-08 10:22:10'),

(9640, 7006, 1, 110.00, 6062, NULL, NULL, '2026-03-08 12:55:11'),

(9641, 7035, 3, 185.00, 6062, NULL, NULL, '2026-03-08 11:53:12'),

(9642, 7012, 2, 8500.00, 6062, NULL, NULL, '2026-03-08 17:52:13'),

(9643, 7016, 3, 33.00, 6062, 9004, NULL, '2026-03-08 18:57:14'),

(9644, 7006, 5, 110.00, 6062, NULL, NULL, '2026-03-08 12:37:15'),

(9645, 7000, 1, 40.00, 6062, 9000, NULL, '2026-03-08 17:49:16'),

(9646, 7017, 5, 115.00, 6062, NULL, NULL, '2026-03-08 11:26:17'),

(9647, 7002, 1, 35.00, 6062, 9000, NULL, '2026-03-08 12:49:18'),

(9648, 7028, 4, 52000.00, 6062, NULL, NULL, '2026-03-08 10:56:19'),

(9649, 7035, 3, 185.00, 6062, NULL, NULL, '2026-03-08 09:18:20'),

(9650, 7011, 1, 180.00, 6062, NULL, NULL, '2026-03-08 15:23:21'),

(9651, 7034, 5, 45.00, 6062, NULL, NULL, '2026-03-08 10:53:22'),

(9652, 7023, 3, 470.00, 6062, NULL, NULL, '2026-03-08 11:01:23'),

(9653, 7020, 1, 105.00, 6062, NULL, NULL, '2026-03-08 16:53:24'),

(9654, 7001, 4, 30.00, 6062, 9000, NULL, '2026-03-08 16:40:25'),

(9655, 7016, 3, 33.00, 6062, 9004, NULL, '2026-03-08 18:42:26'),

(9656, 7033, 1, 270.00, 6062, NULL, NULL, '2026-03-08 14:02:27'),

(9657, 7022, 5, 260.00, 6062, NULL, NULL, '2026-03-08 16:20:28'),

(9658, 7007, 5, 55.00, 6062, NULL, NULL, '2026-03-08 11:13:29'),

(9659, 7012, 1, 8500.00, 6062, NULL, NULL, '2026-03-08 13:20:30'),

(9660, 7029, 5, 12000.00, 6063, NULL, NULL, '2026-03-09 10:58:00'),

(9661, 7003, 1, 120.00, 6063, 9001, NULL, '2026-03-09 17:06:01'),

(9662, 7000, 5, 40.00, 6063, 9000, NULL, '2026-03-09 15:26:02'),

(9663, 7026, 1, 8200.00, 6063, 9016, NULL, '2026-03-09 16:42:03'),

(9664, 7025, 5, 175.00, 6063, NULL, NULL, '2026-03-09 13:22:04'),

(9665, 7008, 3, 250.00, 6063, NULL, NULL, '2026-03-09 18:05:05'),

(9666, 7018, 5, 58.00, 6063, NULL, NULL, '2026-03-09 09:07:06'),

(9667, 7017, 4, 115.00, 6063, NULL, NULL, '2026-03-09 11:50:07'),

(9668, 7025, 2, 175.00, 6063, NULL, NULL, '2026-03-09 15:02:08'),

(9669, 7027, 1, 3100.00, 6063, NULL, NULL, '2026-03-09 15:56:09'),

(9670, 7019, 3, 88.00, 6063, NULL, NULL, '2026-03-09 14:37:10'),

(9671, 7021, 4, 52.00, 6063, NULL, NULL, '2026-03-09 16:39:11'),

(9672, 7030, 3, 125.00, 6063, NULL, NULL, '2026-03-09 14:58:12'),

(9673, 7024, 2, 415.00, 6063, 9015, NULL, '2026-03-09 12:11:13'),

(9674, 7032, 1, 58.00, 6063, NULL, NULL, '2026-03-09 18:16:14'),

(9675, 7012, 1, 8500.00, 6063, NULL, NULL, '2026-03-09 15:34:15'),

(9676, 7023, 1, 470.00, 6063, NULL, NULL, '2026-03-09 09:25:16'),

(9677, 7008, 1, 250.00, 6063, NULL, NULL, '2026-03-09 09:10:17'),

(9678, 7029, 4, 12000.00, 6063, NULL, NULL, '2026-03-09 16:44:18'),

(9679, 7030, 4, 125.00, 6063, NULL, NULL, '2026-03-09 18:46:19'),

(9680, 7024, 4, 415.00, 6063, 9015, NULL, '2026-03-09 13:39:20'),

(9681, 7019, 5, 88.00, 6063, NULL, NULL, '2026-03-09 14:44:21'),

(9682, 7031, 4, 90.00, 6063, NULL, NULL, '2026-03-09 13:05:22'),

(9683, 7001, 2, 30.00, 6063, 9000, NULL, '2026-03-09 11:00:23'),

(9684, 7020, 2, 105.00, 6063, NULL, NULL, '2026-03-09 10:52:24'),

(9685, 7018, 1, 58.00, 6063, NULL, NULL, '2026-03-09 12:54:25'),

(9686, 7029, 1, 12000.00, 6063, NULL, NULL, '2026-03-09 12:30:26'),

(9687, 7013, 2, 3200.00, 6063, NULL, NULL, '2026-03-09 12:27:27'),

(9688, 7003, 5, 120.00, 6063, 9001, NULL, '2026-03-09 12:05:28'),

(9689, 7001, 3, 30.00, 6063, 9000, NULL, '2026-03-09 16:09:29'),

(9690, 7019, 4, 88.00, 6063, NULL, NULL, '2026-03-09 15:01:30'),

(9691, 7020, 4, 105.00, 6064, NULL, NULL, '2026-03-10 14:28:00'),

(9692, 7003, 2, 120.00, 6064, 9001, NULL, '2026-03-10 17:14:01'),

(9693, 7018, 5, 58.00, 6064, NULL, NULL, '2026-03-10 14:58:02'),

(9694, 7006, 5, 110.00, 6064, NULL, NULL, '2026-03-10 16:08:03'),

(9695, 7017, 3, 115.00, 6064, NULL, NULL, '2026-03-10 15:26:04'),

(9696, 7000, 3, 40.00, 6064, 9000, NULL, '2026-03-10 16:51:05'),

(9697, 7033, 2, 270.00, 6064, NULL, NULL, '2026-03-10 18:13:06'),

(9698, 7014, 3, 42.00, 6064, NULL, NULL, '2026-03-10 10:42:07'),

(9699, 7001, 4, 30.00, 6064, 9000, NULL, '2026-03-10 11:11:08'),

(9700, 7031, 2, 90.00, 6064, NULL, NULL, '2026-03-10 11:38:09'),

(9701, 7028, 4, 52000.00, 6064, NULL, NULL, '2026-03-10 10:50:10'),

(9702, 7034, 4, 45.00, 6064, NULL, NULL, '2026-03-10 16:19:11'),

(9703, 7002, 2, 35.00, 6064, 9000, NULL, '2026-03-10 12:35:12'),

(9704, 7035, 1, 185.00, 6064, NULL, NULL, '2026-03-10 09:22:13'),

(9705, 7019, 3, 88.00, 6064, NULL, NULL, '2026-03-10 14:43:14'),

(9706, 7015, 2, 28.00, 6064, NULL, NULL, '2026-03-10 11:52:15'),

(9707, 7003, 5, 120.00, 6064, 9001, NULL, '2026-03-10 09:51:16'),

(9708, 7007, 1, 55.00, 6064, NULL, NULL, '2026-03-10 14:27:17'),

(9709, 7017, 1, 115.00, 6064, NULL, NULL, '2026-03-10 18:14:18'),

(9710, 7016, 1, 33.00, 6064, 9004, NULL, '2026-03-10 17:14:19'),

(9711, 7028, 4, 52000.00, 6064, NULL, NULL, '2026-03-10 13:21:20'),

(9712, 7003, 3, 120.00, 6064, 9001, NULL, '2026-03-10 09:49:21'),

(9713, 7024, 5, 415.00, 6064, 9015, NULL, '2026-03-10 13:57:22'),

(9714, 7022, 2, 260.00, 6064, NULL, NULL, '2026-03-10 17:38:23'),

(9715, 7035, 1, 185.00, 6065, NULL, NULL, '2026-03-11 14:20:00'),

(9716, 7030, 4, 125.00, 6065, NULL, NULL, '2026-03-11 11:27:01'),

(9717, 7028, 1, 52000.00, 6065, NULL, NULL, '2026-03-11 15:48:02'),

(9718, 7029, 1, 12000.00, 6065, NULL, NULL, '2026-03-11 11:57:03'),

(9719, 7026, 5, 8200.00, 6065, 9016, NULL, '2026-03-11 09:40:04'),

(9720, 7031, 5, 90.00, 6065, NULL, NULL, '2026-03-11 13:26:05'),

(9721, 7024, 4, 415.00, 6065, 9015, NULL, '2026-03-11 17:55:06'),

(9722, 7010, 3, 420.00, 6065, NULL, NULL, '2026-03-11 14:58:07'),

(9723, 7019, 3, 88.00, 6065, NULL, NULL, '2026-03-11 09:52:08'),

(9724, 7005, 3, 85.00, 6065, NULL, NULL, '2026-03-11 17:39:09'),

(9725, 7032, 2, 58.00, 6065, NULL, NULL, '2026-03-11 15:28:10'),

(9726, 7024, 2, 415.00, 6065, 9015, NULL, '2026-03-11 17:39:11'),

(9727, 7008, 5, 250.00, 6065, NULL, NULL, '2026-03-11 16:44:12'),

(9728, 7026, 3, 8200.00, 6065, 9016, NULL, '2026-03-11 15:49:13'),

(9729, 7010, 2, 420.00, 6065, NULL, NULL, '2026-03-11 13:05:14'),

(9730, 7009, 1, 480.00, 6065, NULL, NULL, '2026-03-11 17:21:15'),

(9731, 7024, 4, 415.00, 6065, 9015, NULL, '2026-03-11 11:33:16'),

(9732, 7000, 5, 40.00, 6065, 9000, NULL, '2026-03-11 13:13:17'),

(9733, 7015, 1, 28.00, 6065, NULL, NULL, '2026-03-11 17:35:18'),

(9734, 7015, 3, 28.00, 6065, NULL, NULL, '2026-03-11 17:21:19'),

(9735, 7008, 2, 250.00, 6065, NULL, NULL, '2026-03-11 09:01:20'),

(9736, 7021, 5, 52.00, 6065, NULL, NULL, '2026-03-11 18:16:21'),

(9737, 7024, 2, 415.00, 6065, 9015, NULL, '2026-03-11 13:46:22'),

(9738, 7004, 4, 60.00, 6065, 9001, NULL, '2026-03-11 17:07:23'),

(9739, 7029, 1, 12000.00, 6065, NULL, NULL, '2026-03-11 14:16:24'),

(9740, 7020, 5, 105.00, 6065, NULL, NULL, '2026-03-11 14:07:25'),

(9741, 7009, 1, 480.00, 6065, NULL, NULL, '2026-03-11 10:28:26'),

(9742, 7027, 3, 3100.00, 6065, NULL, NULL, '2026-03-11 18:47:27'),

(9743, 7032, 4, 58.00, 6066, NULL, NULL, '2026-03-12 16:08:00'),

(9744, 7024, 5, 415.00, 6066, 9015, NULL, '2026-03-12 17:07:01'),

(9745, 7031, 2, 90.00, 6066, NULL, NULL, '2026-03-12 16:30:02'),

(9746, 7007, 1, 55.00, 6066, NULL, NULL, '2026-03-12 11:35:03'),

(9747, 7026, 3, 8200.00, 6066, 9016, NULL, '2026-03-12 10:38:04'),

(9748, 7026, 4, 8200.00, 6066, 9016, NULL, '2026-03-12 10:07:05'),

(9749, 7004, 3, 60.00, 6066, 9001, NULL, '2026-03-12 18:18:06'),

(9750, 7012, 1, 8500.00, 6066, NULL, NULL, '2026-03-12 17:09:07'),

(9751, 7027, 1, 3100.00, 6066, NULL, NULL, '2026-03-12 14:19:08'),

(9752, 7006, 3, 110.00, 6066, NULL, NULL, '2026-03-12 13:18:09'),

(9753, 7028, 4, 52000.00, 6066, NULL, NULL, '2026-03-12 09:50:10'),

(9754, 7002, 2, 35.00, 6066, 9000, NULL, '2026-03-12 11:50:11'),

(9755, 7029, 5, 12000.00, 6066, NULL, NULL, '2026-03-12 15:03:12'),

(9756, 7016, 3, 33.00, 6066, 9004, NULL, '2026-03-12 13:13:13'),

(9757, 7020, 2, 105.00, 6066, NULL, NULL, '2026-03-12 16:00:14'),

(9758, 7015, 1, 28.00, 6066, NULL, NULL, '2026-03-12 17:22:15'),

(9759, 7007, 1, 55.00, 6066, NULL, NULL, '2026-03-12 09:26:16'),

(9760, 7031, 4, 90.00, 6066, NULL, NULL, '2026-03-12 18:19:17'),

(9761, 7028, 5, 52000.00, 6066, NULL, NULL, '2026-03-12 16:57:18'),

(9762, 7022, 3, 260.00, 6066, NULL, NULL, '2026-03-12 15:30:19'),

(9763, 7025, 5, 175.00, 6066, NULL, NULL, '2026-03-12 11:48:20'),

(9764, 7004, 2, 60.00, 6066, 9001, NULL, '2026-03-12 17:40:21'),

(9765, 7011, 4, 180.00, 6066, NULL, NULL, '2026-03-12 16:42:22'),

(9766, 7004, 4, 60.00, 6066, 9001, NULL, '2026-03-12 11:55:23'),

(9767, 7014, 3, 42.00, 6066, NULL, NULL, '2026-03-12 10:51:24'),

(9768, 7023, 3, 470.00, 6067, NULL, NULL, '2026-03-13 11:11:00'),

(9769, 7034, 3, 45.00, 6067, NULL, NULL, '2026-03-13 10:09:01'),

(9770, 7022, 3, 260.00, 6067, NULL, NULL, '2026-03-13 15:43:02'),

(9771, 7026, 2, 8200.00, 6067, 9016, NULL, '2026-03-13 09:39:03'),

(9772, 7027, 3, 3100.00, 6067, NULL, NULL, '2026-03-13 11:01:04'),

(9773, 7008, 1, 250.00, 6067, NULL, NULL, '2026-03-13 13:24:05'),

(9774, 7026, 1, 8200.00, 6067, 9016, NULL, '2026-03-13 14:09:06'),

(9775, 7021, 4, 52.00, 6067, NULL, NULL, '2026-03-13 14:16:07'),

(9776, 7019, 4, 88.00, 6067, NULL, NULL, '2026-03-13 10:03:08'),

(9777, 7027, 2, 3100.00, 6067, NULL, NULL, '2026-03-13 12:48:09'),

(9778, 7010, 5, 420.00, 6067, NULL, NULL, '2026-03-13 18:15:10'),

(9779, 7005, 4, 85.00, 6067, NULL, NULL, '2026-03-13 17:48:11'),

(9780, 7016, 5, 33.00, 6067, 9004, NULL, '2026-03-13 15:07:12'),

(9781, 7001, 3, 30.00, 6067, 9000, NULL, '2026-03-13 09:20:13'),

(9782, 7008, 4, 250.00, 6067, NULL, NULL, '2026-03-13 17:26:14'),

(9783, 7010, 1, 420.00, 6067, NULL, NULL, '2026-03-13 16:01:15'),

(9784, 7003, 4, 120.00, 6067, 9001, NULL, '2026-03-13 12:58:16'),

(9785, 7021, 1, 52.00, 6067, NULL, NULL, '2026-03-13 13:35:17'),

(9786, 7030, 5, 125.00, 6067, NULL, NULL, '2026-03-13 10:15:18'),

(9787, 7022, 5, 260.00, 6067, NULL, NULL, '2026-03-13 11:19:19'),

(9788, 7004, 5, 60.00, 6067, 9001, NULL, '2026-03-13 15:28:20'),

(9789, 7021, 1, 52.00, 6067, NULL, NULL, '2026-03-13 17:13:21'),

(9790, 7006, 2, 110.00, 6067, NULL, NULL, '2026-03-13 14:34:22'),

(9791, 7033, 2, 270.00, 6067, NULL, NULL, '2026-03-13 12:34:23'),

(9792, 7024, 4, 415.00, 6067, 9015, NULL, '2026-03-13 17:28:24'),

(9793, 7016, 1, 33.00, 6067, 9004, NULL, '2026-03-13 09:52:25'),

(9794, 7010, 4, 420.00, 6067, NULL, NULL, '2026-03-13 18:18:26'),

(9795, 7027, 5, 3100.00, 6068, NULL, NULL, '2026-03-14 14:24:00'),

(9796, 7016, 2, 33.00, 6068, 9004, NULL, '2026-03-14 09:07:01'),

(9797, 7020, 4, 105.00, 6068, NULL, NULL, '2026-03-14 14:59:02'),

(9798, 7002, 2, 35.00, 6068, 9000, NULL, '2026-03-14 16:00:03'),

(9799, 7026, 2, 8200.00, 6068, 9016, NULL, '2026-03-14 09:48:04'),

(9800, 7010, 3, 420.00, 6068, NULL, NULL, '2026-03-14 14:12:05'),

(9801, 7032, 1, 58.00, 6068, NULL, NULL, '2026-03-14 18:40:06'),

(9802, 7020, 3, 105.00, 6068, NULL, NULL, '2026-03-14 12:14:07'),

(9803, 7028, 4, 52000.00, 6068, NULL, NULL, '2026-03-14 14:02:08'),

(9804, 7007, 3, 55.00, 6068, NULL, NULL, '2026-03-14 16:57:09'),

(9805, 7014, 5, 42.00, 6068, NULL, NULL, '2026-03-14 12:00:10'),

(9806, 7002, 2, 35.00, 6068, 9000, NULL, '2026-03-14 15:07:11'),

(9807, 7009, 3, 480.00, 6068, NULL, NULL, '2026-03-14 18:32:12'),

(9808, 7024, 4, 415.00, 6068, 9015, NULL, '2026-03-14 11:35:13'),

(9809, 7027, 2, 3100.00, 6068, NULL, NULL, '2026-03-14 18:43:14'),

(9810, 7035, 5, 185.00, 6068, NULL, NULL, '2026-03-14 18:11:15'),

(9811, 7031, 1, 90.00, 6068, NULL, NULL, '2026-03-14 18:08:16'),

(9812, 7001, 1, 30.00, 6068, 9000, NULL, '2026-03-14 11:16:17'),

(9813, 7034, 5, 45.00, 6068, NULL, NULL, '2026-03-14 12:56:18'),

(9814, 7012, 5, 8500.00, 6068, NULL, NULL, '2026-03-14 13:12:19'),

(9815, 7035, 1, 185.00, 6068, NULL, NULL, '2026-03-14 17:39:20'),

(9816, 7010, 3, 420.00, 6068, NULL, NULL, '2026-03-14 17:56:21'),

(9817, 7025, 4, 175.00, 6068, NULL, NULL, '2026-03-14 09:27:22'),

(9818, 7032, 1, 58.00, 6068, NULL, NULL, '2026-03-14 14:27:23'),

(9819, 7024, 4, 415.00, 6068, 9015, NULL, '2026-03-14 13:07:24'),

(9820, 7023, 5, 470.00, 6068, NULL, NULL, '2026-03-14 16:31:25'),

(9821, 7002, 3, 35.00, 6068, 9000, NULL, '2026-03-14 17:48:26'),

(9822, 7006, 1, 110.00, 6068, NULL, NULL, '2026-03-14 12:03:27'),

(9823, 7030, 3, 125.00, 6068, NULL, NULL, '2026-03-14 15:34:28'),

(9824, 7022, 5, 260.00, 6069, NULL, NULL, '2026-03-15 09:18:00'),

(9825, 7003, 4, 120.00, 6069, 9001, NULL, '2026-03-15 15:06:01'),

(9826, 7014, 5, 42.00, 6069, NULL, NULL, '2026-03-15 15:14:02'),

(9827, 7011, 5, 180.00, 6069, NULL, NULL, '2026-03-15 18:00:03'),

(9828, 7029, 4, 12000.00, 6069, NULL, NULL, '2026-03-15 15:29:04'),

(9829, 7016, 4, 33.00, 6069, 9004, NULL, '2026-03-15 18:39:05'),

(9830, 7013, 1, 3200.00, 6069, NULL, NULL, '2026-03-15 14:41:06'),

(9831, 7009, 1, 480.00, 6069, NULL, NULL, '2026-03-15 16:33:07'),

(9832, 7000, 3, 40.00, 6069, 9000, NULL, '2026-03-15 18:12:08'),

(9833, 7001, 1, 30.00, 6069, 9000, NULL, '2026-03-15 10:00:09'),

(9834, 7006, 5, 110.00, 6069, NULL, NULL, '2026-03-15 10:37:10'),

(9835, 7023, 2, 470.00, 6069, NULL, NULL, '2026-03-15 18:08:11'),

(9836, 7023, 5, 470.00, 6069, NULL, NULL, '2026-03-15 13:22:12'),

(9837, 7019, 4, 88.00, 6069, NULL, NULL, '2026-03-15 16:46:13'),

(9838, 7026, 5, 8200.00, 6069, 9016, NULL, '2026-03-15 16:11:14'),

(9839, 7007, 2, 55.00, 6069, NULL, NULL, '2026-03-15 11:51:15'),

(9840, 7014, 1, 42.00, 6069, NULL, NULL, '2026-03-15 09:08:16'),

(9841, 7000, 3, 40.00, 6069, 9000, NULL, '2026-03-15 18:27:17'),

(9842, 7004, 5, 60.00, 6069, 9001, NULL, '2026-03-15 14:19:18'),

(9843, 7014, 5, 42.00, 6069, NULL, NULL, '2026-03-15 17:49:19'),

(9844, 7012, 2, 8500.00, 6069, NULL, NULL, '2026-03-15 11:30:20'),

(9845, 7034, 3, 45.00, 6069, NULL, NULL, '2026-03-15 18:21:21'),

(9846, 7011, 3, 180.00, 6069, NULL, NULL, '2026-03-15 14:00:22'),

(9847, 7000, 5, 40.00, 6069, 9000, NULL, '2026-03-15 18:42:23'),

(9848, 7030, 2, 125.00, 6069, NULL, NULL, '2026-03-15 09:15:24'),

(9849, 7030, 5, 125.00, 6069, NULL, NULL, '2026-03-15 17:54:25'),

(9850, 7008, 1, 250.00, 6069, NULL, NULL, '2026-03-15 15:22:26'),

(9851, 7030, 3, 125.00, 6070, NULL, NULL, '2026-03-16 11:21:00'),

(9852, 7011, 5, 180.00, 6070, NULL, NULL, '2026-03-16 12:11:01'),

(9853, 7028, 2, 52000.00, 6070, NULL, NULL, '2026-03-16 09:11:02'),

(9854, 7006, 3, 110.00, 6070, NULL, NULL, '2026-03-16 10:01:03'),

(9855, 7034, 2, 45.00, 6070, NULL, NULL, '2026-03-16 15:41:04'),

(9856, 7002, 1, 35.00, 6070, 9000, NULL, '2026-03-16 14:59:05'),

(9857, 7014, 2, 42.00, 6070, NULL, NULL, '2026-03-16 13:29:06'),

(9858, 7005, 2, 85.00, 6070, NULL, NULL, '2026-03-16 14:51:07'),

(9859, 7034, 3, 45.00, 6070, NULL, NULL, '2026-03-16 11:33:08'),

(9860, 7023, 5, 470.00, 6070, NULL, NULL, '2026-03-16 15:56:09'),

(9861, 7017, 1, 115.00, 6070, NULL, NULL, '2026-03-16 10:09:10'),

(9862, 7011, 2, 180.00, 6070, NULL, NULL, '2026-03-16 12:12:11'),

(9863, 7004, 5, 60.00, 6070, 9001, NULL, '2026-03-16 15:44:12'),

(9864, 7026, 3, 8200.00, 6070, 9016, NULL, '2026-03-16 14:38:13'),

(9865, 7011, 4, 180.00, 6070, NULL, NULL, '2026-03-16 12:58:14'),

(9866, 7016, 1, 33.00, 6070, 9004, NULL, '2026-03-16 18:37:15'),

(9867, 7023, 2, 470.00, 6070, NULL, NULL, '2026-03-16 17:18:16'),

(9868, 7011, 2, 180.00, 6070, NULL, NULL, '2026-03-16 14:15:17'),

(9869, 7016, 1, 33.00, 6070, 9004, NULL, '2026-03-16 13:55:18'),

(9870, 7028, 2, 52000.00, 6070, NULL, NULL, '2026-03-16 17:37:19'),

(9871, 7009, 4, 480.00, 6070, NULL, NULL, '2026-03-16 12:46:20'),

(9872, 7024, 1, 415.00, 6070, 9015, NULL, '2026-03-16 16:50:21'),

(9873, 7004, 5, 60.00, 6070, 9001, NULL, '2026-03-16 10:10:22'),

(9874, 7018, 5, 58.00, 6070, NULL, NULL, '2026-03-16 15:48:23'),

(9875, 7002, 5, 35.00, 6070, 9000, NULL, '2026-03-16 14:31:24'),

(9876, 7016, 1, 33.00, 6071, 9004, NULL, '2026-03-17 10:04:00'),

(9877, 7007, 3, 55.00, 6071, NULL, NULL, '2026-03-17 09:34:01'),

(9878, 7012, 2, 8500.00, 6071, NULL, NULL, '2026-03-17 14:12:02'),

(9879, 7020, 3, 105.00, 6071, NULL, NULL, '2026-03-17 13:19:03'),

(9880, 7009, 3, 480.00, 6071, NULL, NULL, '2026-03-17 12:45:04'),

(9881, 7031, 5, 90.00, 6071, NULL, NULL, '2026-03-17 11:54:05'),

(9882, 7029, 5, 12000.00, 6071, NULL, NULL, '2026-03-17 13:00:06'),

(9883, 7010, 3, 420.00, 6071, NULL, NULL, '2026-03-17 13:52:07'),

(9884, 7004, 3, 60.00, 6071, 9001, NULL, '2026-03-17 15:25:08'),

(9885, 7004, 5, 60.00, 6071, 9001, NULL, '2026-03-17 09:30:09'),

(9886, 7003, 5, 120.00, 6071, 9001, NULL, '2026-03-17 11:55:10'),

(9887, 7026, 4, 8200.00, 6071, 9016, NULL, '2026-03-17 12:14:11'),

(9888, 7024, 2, 415.00, 6071, 9015, NULL, '2026-03-17 16:14:12'),

(9889, 7003, 5, 120.00, 6071, 9001, NULL, '2026-03-17 18:50:13'),

(9890, 7016, 5, 33.00, 6071, 9004, NULL, '2026-03-17 16:46:14'),

(9891, 7011, 4, 180.00, 6071, NULL, NULL, '2026-03-17 14:50:15'),

(9892, 7025, 1, 175.00, 6071, NULL, NULL, '2026-03-17 14:54:16'),

(9893, 7020, 2, 105.00, 6071, NULL, NULL, '2026-03-17 15:49:17'),

(9894, 7015, 4, 28.00, 6071, NULL, NULL, '2026-03-17 12:28:18'),

(9895, 7018, 4, 58.00, 6071, NULL, NULL, '2026-03-17 17:01:19'),

(9896, 7013, 3, 3200.00, 6071, NULL, NULL, '2026-03-17 11:36:20'),

(9897, 7006, 2, 110.00, 6071, NULL, NULL, '2026-03-17 13:47:21'),

(9898, 7011, 1, 180.00, 6071, NULL, NULL, '2026-03-17 16:51:22'),

(9899, 7017, 3, 115.00, 6071, NULL, NULL, '2026-03-17 14:14:23'),

(9900, 7011, 4, 180.00, 6071, NULL, NULL, '2026-03-17 15:43:24'),

(9901, 7033, 4, 270.00, 6071, NULL, NULL, '2026-03-17 17:19:25'),

(9902, 7010, 5, 420.00, 6072, NULL, NULL, '2026-03-18 12:32:00'),

(9903, 7032, 4, 58.00, 6072, NULL, NULL, '2026-03-18 13:12:01'),

(9904, 7027, 1, 3100.00, 6072, NULL, NULL, '2026-03-18 11:28:02'),

(9905, 7006, 1, 110.00, 6072, NULL, NULL, '2026-03-18 15:38:03'),

(9906, 7035, 2, 185.00, 6072, NULL, NULL, '2026-03-18 17:21:04'),

(9907, 7007, 5, 55.00, 6072, NULL, NULL, '2026-03-18 16:29:05'),

(9908, 7004, 4, 60.00, 6072, 9001, NULL, '2026-03-18 18:02:06'),

(9909, 7021, 1, 52.00, 6072, NULL, NULL, '2026-03-18 13:41:07'),

(9910, 7033, 4, 270.00, 6072, NULL, NULL, '2026-03-18 14:44:08'),

(9911, 7011, 3, 180.00, 6072, NULL, NULL, '2026-03-18 15:39:09'),

(9912, 7025, 2, 175.00, 6072, NULL, NULL, '2026-03-18 15:15:10'),

(9913, 7007, 2, 55.00, 6072, NULL, NULL, '2026-03-18 18:46:11'),

(9914, 7004, 4, 60.00, 6072, 9001, NULL, '2026-03-18 16:24:12'),

(9915, 7012, 2, 8500.00, 6072, NULL, NULL, '2026-03-18 18:06:13'),

(9916, 7034, 4, 45.00, 6072, NULL, NULL, '2026-03-18 09:15:14'),

(9917, 7021, 2, 52.00, 6072, NULL, NULL, '2026-03-18 13:56:15'),

(9918, 7005, 5, 85.00, 6072, NULL, NULL, '2026-03-18 13:42:16'),

(9919, 7002, 1, 35.00, 6072, 9000, NULL, '2026-03-18 12:58:17'),

(9920, 7026, 4, 8200.00, 6072, 9016, NULL, '2026-03-18 15:48:18'),

(9921, 7019, 5, 88.00, 6072, NULL, NULL, '2026-03-18 10:23:19'),

(9922, 7020, 1, 105.00, 6072, NULL, NULL, '2026-03-18 10:32:20'),

(9923, 7010, 3, 420.00, 6072, NULL, NULL, '2026-03-18 15:28:21'),

(9924, 7010, 2, 420.00, 6072, NULL, NULL, '2026-03-18 13:13:22'),

(9925, 7016, 5, 33.00, 6072, 9004, NULL, '2026-03-18 09:29:23'),

(9926, 7024, 1, 415.00, 6072, 9015, NULL, '2026-03-18 10:40:24'),

(9927, 7018, 4, 58.00, 6072, NULL, NULL, '2026-03-18 15:21:25'),

(9928, 7015, 4, 28.00, 6072, NULL, NULL, '2026-03-18 12:25:26'),

(9929, 7026, 1, 8200.00, 6072, 9016, NULL, '2026-03-18 09:16:27'),

(9930, 7008, 1, 250.00, 6072, NULL, NULL, '2026-03-18 11:20:28'),

(9931, 7001, 4, 30.00, 6072, 9000, NULL, '2026-03-18 16:29:29'),

(9932, 7009, 2, 480.00, 6073, NULL, NULL, '2026-03-19 10:51:00'),

(9933, 7028, 2, 52000.00, 6073, NULL, NULL, '2026-03-19 11:02:01'),

(9934, 7001, 4, 30.00, 6073, 9000, NULL, '2026-03-19 17:06:02'),

(9935, 7023, 3, 470.00, 6073, NULL, NULL, '2026-03-19 14:35:03'),

(9936, 7003, 2, 120.00, 6073, 9001, NULL, '2026-03-19 18:13:04'),

(9937, 7001, 5, 30.00, 6073, 9000, NULL, '2026-03-19 15:27:05'),

(9938, 7008, 1, 250.00, 6073, NULL, NULL, '2026-03-19 12:13:06'),

(9939, 7009, 1, 480.00, 6073, NULL, NULL, '2026-03-19 14:20:07'),

(9940, 7020, 2, 105.00, 6073, NULL, NULL, '2026-03-19 09:25:08'),

(9941, 7032, 3, 58.00, 6073, NULL, NULL, '2026-03-19 09:24:09'),

(9942, 7025, 2, 175.00, 6073, NULL, NULL, '2026-03-19 16:14:10'),

(9943, 7012, 1, 8500.00, 6073, NULL, NULL, '2026-03-19 13:41:11'),

(9944, 7024, 5, 415.00, 6073, 9015, NULL, '2026-03-19 14:02:12'),

(9945, 7025, 1, 175.00, 6073, NULL, NULL, '2026-03-19 12:26:13'),

(9946, 7006, 3, 110.00, 6073, NULL, NULL, '2026-03-19 18:31:14'),

(9947, 7004, 1, 60.00, 6073, 9001, NULL, '2026-03-19 17:50:15'),

(9948, 7025, 5, 175.00, 6073, NULL, NULL, '2026-03-19 11:16:16'),

(9949, 7018, 1, 58.00, 6073, NULL, NULL, '2026-03-19 18:20:17'),

(9950, 7016, 4, 33.00, 6073, 9004, NULL, '2026-03-19 11:21:18'),

(9951, 7003, 2, 120.00, 6073, 9001, NULL, '2026-03-19 14:54:19'),

(9952, 7018, 4, 58.00, 6073, NULL, NULL, '2026-03-19 10:21:20'),

(9953, 7028, 1, 52000.00, 6073, NULL, NULL, '2026-03-19 18:58:21'),

(9954, 7020, 5, 105.00, 6073, NULL, NULL, '2026-03-19 16:24:22'),

(9955, 7005, 5, 85.00, 6073, NULL, NULL, '2026-03-19 12:32:23'),

(9956, 7002, 5, 35.00, 6073, 9000, NULL, '2026-03-19 09:14:24'),

(9957, 7013, 2, 3200.00, 6074, NULL, NULL, '2026-03-20 11:05:00'),

(9958, 7014, 2, 42.00, 6074, NULL, NULL, '2026-03-20 18:35:01'),

(9959, 7000, 2, 40.00, 6074, 9000, NULL, '2026-03-20 12:32:02'),

(9960, 7020, 1, 105.00, 6074, NULL, NULL, '2026-03-20 15:46:03'),

(9961, 7034, 4, 45.00, 6074, NULL, NULL, '2026-03-20 13:10:04'),

(9962, 7004, 2, 60.00, 6074, 9001, NULL, '2026-03-20 12:27:05'),

(9963, 7022, 2, 260.00, 6074, NULL, NULL, '2026-03-20 18:15:06'),

(9964, 7002, 3, 35.00, 6074, 9000, NULL, '2026-03-20 13:36:07'),

(9965, 7012, 4, 8500.00, 6074, NULL, NULL, '2026-03-20 12:17:08'),

(9966, 7024, 4, 415.00, 6074, 9015, NULL, '2026-03-20 10:23:09'),

(9967, 7002, 4, 35.00, 6074, 9000, NULL, '2026-03-20 15:10:10'),

(9968, 7010, 4, 420.00, 6074, NULL, NULL, '2026-03-20 16:27:11'),

(9969, 7035, 5, 185.00, 6074, NULL, NULL, '2026-03-20 18:47:12'),

(9970, 7028, 4, 52000.00, 6074, NULL, NULL, '2026-03-20 11:52:13'),

(9971, 7006, 4, 110.00, 6074, NULL, NULL, '2026-03-20 09:48:14'),

(9972, 7025, 4, 175.00, 6074, NULL, NULL, '2026-03-20 15:54:15'),

(9973, 7025, 1, 175.00, 6074, NULL, NULL, '2026-03-20 13:38:16'),

(9974, 7016, 5, 33.00, 6074, 9004, NULL, '2026-03-20 11:35:17'),

(9975, 7029, 2, 12000.00, 6074, NULL, NULL, '2026-03-20 13:24:18'),

(9976, 7002, 4, 35.00, 6074, 9000, NULL, '2026-03-20 13:29:19'),

(9977, 7001, 3, 30.00, 6074, 9000, NULL, '2026-03-20 15:35:20'),

(9978, 7005, 5, 85.00, 6074, NULL, NULL, '2026-03-20 16:04:21'),

(9979, 7033, 3, 270.00, 6074, NULL, NULL, '2026-03-20 11:45:22'),

(9980, 7002, 1, 35.00, 6075, 9000, NULL, '2026-03-21 15:25:00'),

(9981, 7003, 5, 120.00, 6075, 9001, NULL, '2026-03-21 10:33:01'),

(9982, 7034, 2, 45.00, 6075, NULL, NULL, '2026-03-21 15:10:02'),

(9983, 7003, 4, 120.00, 6075, 9001, NULL, '2026-03-21 13:44:03'),

(9984, 7027, 3, 3100.00, 6075, NULL, NULL, '2026-03-21 17:34:04'),

(9985, 7029, 4, 12000.00, 6075, NULL, NULL, '2026-03-21 18:19:05'),

(9986, 7015, 4, 28.00, 6075, NULL, NULL, '2026-03-21 10:06:06'),

(9987, 7008, 5, 250.00, 6075, NULL, NULL, '2026-03-21 14:52:07'),

(9988, 7029, 2, 12000.00, 6075, NULL, NULL, '2026-03-21 13:47:08'),

(9989, 7013, 2, 3200.00, 6075, NULL, NULL, '2026-03-21 15:44:09'),

(9990, 7003, 3, 120.00, 6075, 9001, NULL, '2026-03-21 09:10:10'),

(9991, 7016, 4, 33.00, 6075, 9004, NULL, '2026-03-21 09:06:11'),

(9992, 7014, 1, 42.00, 6075, NULL, NULL, '2026-03-21 15:33:12'),

(9993, 7035, 4, 185.00, 6075, NULL, NULL, '2026-03-21 13:46:13'),

(9994, 7009, 4, 480.00, 6075, NULL, NULL, '2026-03-21 11:11:14'),

(9995, 7000, 3, 40.00, 6075, 9000, NULL, '2026-03-21 11:45:15'),

(9996, 7006, 2, 110.00, 6075, NULL, NULL, '2026-03-21 12:31:16'),

(9997, 7015, 2, 28.00, 6075, NULL, NULL, '2026-03-21 17:07:17'),

(9998, 7034, 4, 45.00, 6075, NULL, NULL, '2026-03-21 18:52:18'),

(9999, 7023, 2, 470.00, 6075, NULL, NULL, '2026-03-21 11:12:19'),

(10000, 7016, 1, 33.00, 6075, 9004, NULL, '2026-03-21 11:51:20'),

(10001, 7035, 2, 185.00, 6075, NULL, NULL, '2026-03-21 13:57:21'),

(10002, 7032, 4, 58.00, 6075, NULL, NULL, '2026-03-21 16:40:22'),

(10003, 7029, 5, 12000.00, 6075, NULL, NULL, '2026-03-21 10:55:23'),

(10004, 7024, 2, 415.00, 6075, 9015, NULL, '2026-03-21 10:18:24'),

(10005, 7012, 1, 8500.00, 6076, NULL, NULL, '2026-03-22 14:01:00'),

(10006, 7019, 3, 88.00, 6076, NULL, NULL, '2026-03-22 09:51:01'),

(10007, 7001, 3, 30.00, 6076, 9000, NULL, '2026-03-22 16:14:02'),

(10008, 7002, 5, 35.00, 6076, 9000, NULL, '2026-03-22 16:25:03'),

(10009, 7015, 5, 28.00, 6076, NULL, NULL, '2026-03-22 10:22:04'),

(10010, 7027, 4, 3100.00, 6076, NULL, NULL, '2026-03-22 16:42:05'),

(10011, 7014, 1, 42.00, 6076, NULL, NULL, '2026-03-22 15:18:06'),

(10012, 7026, 5, 8200.00, 6076, 9016, NULL, '2026-03-22 12:45:07'),

(10013, 7000, 2, 40.00, 6076, 9000, NULL, '2026-03-22 17:56:08'),

(10014, 7013, 5, 3200.00, 6076, NULL, NULL, '2026-03-22 17:02:09'),

(10015, 7034, 2, 45.00, 6076, NULL, NULL, '2026-03-22 16:50:10'),

(10016, 7025, 1, 175.00, 6076, NULL, NULL, '2026-03-22 13:53:11'),

(10017, 7014, 5, 42.00, 6076, NULL, NULL, '2026-03-22 16:10:12'),

(10018, 7030, 4, 125.00, 6076, NULL, NULL, '2026-03-22 10:30:13'),

(10019, 7029, 5, 12000.00, 6076, NULL, NULL, '2026-03-22 12:15:14'),

(10020, 7024, 2, 415.00, 6076, 9015, NULL, '2026-03-22 11:48:15'),

(10021, 7011, 1, 180.00, 6076, NULL, NULL, '2026-03-22 10:27:16'),

(10022, 7020, 1, 105.00, 6076, NULL, NULL, '2026-03-22 11:59:17'),

(10023, 7000, 3, 40.00, 6076, 9000, NULL, '2026-03-22 15:49:18'),

(10024, 7003, 3, 120.00, 6076, 9001, NULL, '2026-03-22 12:46:19'),

(10025, 7006, 3, 110.00, 6076, NULL, NULL, '2026-03-22 16:57:20'),

(10026, 7010, 1, 420.00, 6076, NULL, NULL, '2026-03-22 11:59:21'),

(10027, 7000, 5, 40.00, 6076, 9000, NULL, '2026-03-22 16:05:22'),

(10028, 7022, 3, 260.00, 6076, NULL, NULL, '2026-03-22 12:59:23'),

(10029, 7015, 5, 28.00, 6076, NULL, NULL, '2026-03-22 18:04:24'),

(10030, 7030, 3, 125.00, 6076, NULL, NULL, '2026-03-22 15:58:25'),

(10031, 7016, 2, 33.00, 6077, 9004, NULL, '2026-03-23 12:44:00'),

(10032, 7022, 1, 260.00, 6077, NULL, NULL, '2026-03-23 11:54:01'),

(10033, 7022, 4, 260.00, 6077, NULL, NULL, '2026-03-23 15:19:02'),

(10034, 7024, 2, 415.00, 6077, 9015, NULL, '2026-03-23 09:35:03'),

(10035, 7026, 4, 8200.00, 6077, 9016, NULL, '2026-03-23 14:27:04'),

(10036, 7000, 4, 40.00, 6077, 9000, NULL, '2026-03-23 14:48:05'),

(10037, 7005, 4, 85.00, 6077, NULL, NULL, '2026-03-23 15:04:06'),

(10038, 7000, 5, 40.00, 6077, 9000, NULL, '2026-03-23 13:18:07'),

(10039, 7011, 2, 180.00, 6077, NULL, NULL, '2026-03-23 17:25:08'),

(10040, 7013, 1, 3200.00, 6077, NULL, NULL, '2026-03-23 11:20:09'),

(10041, 7020, 5, 105.00, 6077, NULL, NULL, '2026-03-23 09:54:10'),

(10042, 7031, 3, 90.00, 6077, NULL, NULL, '2026-03-23 16:41:11'),

(10043, 7034, 2, 45.00, 6077, NULL, NULL, '2026-03-23 18:08:12'),

(10044, 7008, 4, 250.00, 6077, NULL, NULL, '2026-03-23 16:18:13'),

(10045, 7035, 2, 185.00, 6077, NULL, NULL, '2026-03-23 12:13:14'),

(10046, 7031, 2, 90.00, 6077, NULL, NULL, '2026-03-23 09:23:15'),

(10047, 7001, 5, 30.00, 6077, 9000, NULL, '2026-03-23 10:43:16'),

(10048, 7027, 2, 3100.00, 6077, NULL, NULL, '2026-03-23 15:27:17'),

(10049, 7017, 2, 115.00, 6077, NULL, NULL, '2026-03-23 09:06:18'),

(10050, 7015, 3, 28.00, 6077, NULL, NULL, '2026-03-23 16:11:19'),

(10051, 7018, 1, 58.00, 6077, NULL, NULL, '2026-03-23 10:32:20'),

(10052, 7006, 3, 110.00, 6077, NULL, NULL, '2026-03-23 18:27:21'),

(10053, 7030, 2, 125.00, 6077, NULL, NULL, '2026-03-23 15:15:22'),

(10054, 7020, 1, 105.00, 6077, NULL, NULL, '2026-03-23 10:15:23'),

(10055, 7016, 4, 33.00, 6077, 9004, NULL, '2026-03-23 16:19:24'),

(10056, 7015, 5, 28.00, 6077, NULL, NULL, '2026-03-23 11:41:25'),

(10057, 7021, 4, 52.00, 6077, NULL, NULL, '2026-03-23 10:49:26'),

(10058, 7000, 4, 40.00, 6077, 9000, NULL, '2026-03-23 15:17:27'),

(10059, 7027, 2, 3100.00, 6078, NULL, NULL, '2026-03-24 10:35:00'),

(10060, 7004, 3, 60.00, 6078, 9001, NULL, '2026-03-24 09:05:01'),

(10061, 7032, 1, 58.00, 6078, NULL, NULL, '2026-03-24 17:19:02'),

(10062, 7001, 3, 30.00, 6078, 9000, NULL, '2026-03-24 17:10:03'),

(10063, 7015, 4, 28.00, 6078, NULL, NULL, '2026-03-24 09:15:04'),

(10064, 7013, 3, 3200.00, 6078, NULL, NULL, '2026-03-24 09:33:05'),

(10065, 7017, 3, 115.00, 6078, NULL, NULL, '2026-03-24 17:28:06'),

(10066, 7003, 2, 120.00, 6078, 9001, NULL, '2026-03-24 18:31:07'),

(10067, 7027, 3, 3100.00, 6078, NULL, NULL, '2026-03-24 17:58:08'),

(10068, 7000, 3, 40.00, 6078, 9000, NULL, '2026-03-24 18:34:09'),

(10069, 7035, 5, 185.00, 6078, NULL, NULL, '2026-03-24 12:44:10'),

(10070, 7007, 1, 55.00, 6078, NULL, NULL, '2026-03-24 09:15:11'),

(10071, 7021, 1, 52.00, 6078, NULL, NULL, '2026-03-24 12:09:12'),

(10072, 7000, 3, 40.00, 6078, 9000, NULL, '2026-03-24 12:08:13'),

(10073, 7022, 5, 260.00, 6078, NULL, NULL, '2026-03-24 17:13:14'),

(10074, 7026, 5, 8200.00, 6078, 9016, NULL, '2026-03-24 14:17:15'),

(10075, 7026, 2, 8200.00, 6078, 9016, NULL, '2026-03-24 18:27:16'),

(10076, 7017, 1, 115.00, 6078, NULL, NULL, '2026-03-24 17:16:17'),

(10077, 7027, 3, 3100.00, 6078, NULL, NULL, '2026-03-24 15:41:18'),

(10078, 7016, 2, 33.00, 6078, 9004, NULL, '2026-03-24 15:29:19'),

(10079, 7008, 1, 250.00, 6078, NULL, NULL, '2026-03-24 13:43:20'),

(10080, 7014, 4, 42.00, 6078, NULL, NULL, '2026-03-24 11:34:21'),

(10081, 7027, 2, 3100.00, 6078, NULL, NULL, '2026-03-24 10:40:22'),

(10082, 7012, 2, 8500.00, 6079, NULL, NULL, '2026-03-25 11:24:00'),

(10083, 7003, 5, 120.00, 6079, 9001, NULL, '2026-03-25 13:03:01'),

(10084, 7017, 3, 115.00, 6079, NULL, NULL, '2026-03-25 12:43:02'),

(10085, 7029, 5, 12000.00, 6079, NULL, NULL, '2026-03-25 15:45:03'),

(10086, 7016, 4, 33.00, 6079, 9004, NULL, '2026-03-25 11:28:04'),

(10087, 7024, 3, 415.00, 6079, 9015, NULL, '2026-03-25 16:32:05'),

(10088, 7035, 3, 185.00, 6079, NULL, NULL, '2026-03-25 13:27:06'),

(10089, 7012, 5, 8500.00, 6079, NULL, NULL, '2026-03-25 12:19:07'),

(10090, 7030, 1, 125.00, 6079, NULL, NULL, '2026-03-25 13:26:08'),

(10091, 7027, 3, 3100.00, 6079, NULL, NULL, '2026-03-25 10:40:09'),

(10092, 7024, 1, 415.00, 6079, 9015, NULL, '2026-03-25 10:46:10'),

(10093, 7002, 2, 35.00, 6079, 9000, NULL, '2026-03-25 10:10:11'),

(10094, 7004, 5, 60.00, 6079, 9001, NULL, '2026-03-25 09:05:12'),

(10095, 7004, 3, 60.00, 6079, 9001, NULL, '2026-03-25 17:59:13'),

(10096, 7014, 4, 42.00, 6079, NULL, NULL, '2026-03-25 09:27:14'),

(10097, 7007, 5, 55.00, 6079, NULL, NULL, '2026-03-25 11:30:15'),

(10098, 7034, 4, 45.00, 6079, NULL, NULL, '2026-03-25 17:43:16'),

(10099, 7034, 5, 45.00, 6079, NULL, NULL, '2026-03-25 10:25:17'),

(10100, 7029, 1, 12000.00, 6079, NULL, NULL, '2026-03-25 18:12:18'),

(10101, 7020, 1, 105.00, 6079, NULL, NULL, '2026-03-25 15:44:19'),

(10102, 7008, 5, 250.00, 6079, NULL, NULL, '2026-03-25 14:15:20'),

(10103, 7001, 5, 30.00, 6079, 9000, NULL, '2026-03-25 18:02:21'),

(10104, 7007, 5, 55.00, 6079, NULL, NULL, '2026-03-25 16:10:22'),

(10105, 7009, 5, 480.00, 6079, NULL, NULL, '2026-03-25 12:11:23'),

(10106, 7011, 1, 180.00, 6079, NULL, NULL, '2026-03-25 14:53:24'),

(10107, 7011, 2, 180.00, 6079, NULL, NULL, '2026-03-25 17:22:25'),

(10108, 7033, 1, 270.00, 6079, NULL, NULL, '2026-03-25 15:31:26'),

(10109, 7024, 2, 415.00, 6080, 9015, NULL, '2026-03-26 16:25:00'),

(10110, 7006, 3, 110.00, 6080, NULL, NULL, '2026-03-26 13:23:01'),

(10111, 7023, 4, 470.00, 6080, NULL, NULL, '2026-03-26 11:34:02'),

(10112, 7032, 3, 58.00, 6080, NULL, NULL, '2026-03-26 10:28:03'),

(10113, 7034, 4, 45.00, 6080, NULL, NULL, '2026-03-26 11:08:04'),

(10114, 7031, 3, 90.00, 6080, NULL, NULL, '2026-03-26 15:00:05'),

(10115, 7034, 3, 45.00, 6080, NULL, NULL, '2026-03-26 12:07:06'),

(10116, 7020, 2, 105.00, 6080, NULL, NULL, '2026-03-26 13:02:07'),

(10117, 7024, 2, 415.00, 6080, 9015, NULL, '2026-03-26 15:26:08'),

(10118, 7017, 3, 115.00, 6080, NULL, NULL, '2026-03-26 09:10:09'),

(10119, 7005, 2, 85.00, 6080, NULL, NULL, '2026-03-26 16:42:10'),

(10120, 7016, 3, 33.00, 6080, 9004, NULL, '2026-03-26 10:26:11'),

(10121, 7033, 4, 270.00, 6080, NULL, NULL, '2026-03-26 17:31:12'),

(10122, 7002, 2, 35.00, 6080, 9000, NULL, '2026-03-26 14:48:13'),

(10123, 7003, 4, 120.00, 6080, 9001, NULL, '2026-03-26 17:46:14'),

(10124, 7013, 4, 3200.00, 6080, NULL, NULL, '2026-03-26 11:07:15'),

(10125, 7018, 1, 58.00, 6080, NULL, NULL, '2026-03-26 09:08:16'),

(10126, 7005, 2, 85.00, 6080, NULL, NULL, '2026-03-26 14:32:17'),

(10127, 7034, 1, 45.00, 6080, NULL, NULL, '2026-03-26 12:03:18'),

(10128, 7002, 3, 35.00, 6080, 9000, NULL, '2026-03-26 15:38:19'),

(10129, 7033, 1, 270.00, 6080, NULL, NULL, '2026-03-26 15:30:20'),

(10130, 7002, 3, 35.00, 6080, 9000, NULL, '2026-03-26 13:31:21'),

(10131, 7024, 1, 415.00, 6080, 9015, NULL, '2026-03-26 15:15:22'),

(10132, 7003, 4, 120.00, 6081, 9001, NULL, '2026-03-27 11:16:00'),

(10133, 7017, 4, 115.00, 6081, NULL, NULL, '2026-03-27 14:21:01'),

(10134, 7016, 3, 33.00, 6081, 9004, NULL, '2026-03-27 10:06:02'),

(10135, 7003, 1, 120.00, 6081, 9001, NULL, '2026-03-27 17:49:03'),

(10136, 7023, 2, 470.00, 6081, NULL, NULL, '2026-03-27 14:23:04'),

(10137, 7020, 3, 105.00, 6081, NULL, NULL, '2026-03-27 18:33:05'),

(10138, 7010, 5, 420.00, 6081, NULL, NULL, '2026-03-27 14:15:06'),

(10139, 7035, 3, 185.00, 6081, NULL, NULL, '2026-03-27 12:37:07'),

(10140, 7005, 4, 85.00, 6081, NULL, NULL, '2026-03-27 10:56:08'),

(10141, 7028, 1, 52000.00, 6081, NULL, NULL, '2026-03-27 11:40:09'),

(10142, 7010, 5, 420.00, 6081, NULL, NULL, '2026-03-27 10:02:10'),

(10143, 7000, 5, 40.00, 6081, 9000, NULL, '2026-03-27 12:12:11'),

(10144, 7001, 4, 30.00, 6081, 9000, NULL, '2026-03-27 10:04:12'),

(10145, 7016, 5, 33.00, 6081, 9004, NULL, '2026-03-27 18:21:13'),

(10146, 7032, 3, 58.00, 6081, NULL, NULL, '2026-03-27 16:48:14'),

(10147, 7015, 2, 28.00, 6081, NULL, NULL, '2026-03-27 17:46:15'),

(10148, 7012, 2, 8500.00, 6081, NULL, NULL, '2026-03-27 09:08:16'),

(10149, 7010, 2, 420.00, 6081, NULL, NULL, '2026-03-27 15:35:17'),

(10150, 7023, 3, 470.00, 6081, NULL, NULL, '2026-03-27 17:22:18'),

(10151, 7029, 3, 12000.00, 6081, NULL, NULL, '2026-03-27 16:40:19'),

(10152, 7002, 1, 35.00, 6081, 9000, NULL, '2026-03-27 15:04:20'),

(10153, 7007, 4, 55.00, 6081, NULL, NULL, '2026-03-27 15:33:21'),

(10154, 7027, 5, 3100.00, 6081, NULL, NULL, '2026-03-27 09:10:22'),

(10155, 7009, 5, 480.00, 6081, NULL, NULL, '2026-03-27 13:44:23'),

(10156, 7011, 2, 180.00, 6081, NULL, NULL, '2026-03-27 13:02:24'),

(10157, 7008, 5, 250.00, 6081, NULL, NULL, '2026-03-27 09:50:25'),

(10158, 7002, 2, 35.00, 6081, 9000, NULL, '2026-03-27 15:31:26'),

(10159, 7009, 5, 480.00, 6081, NULL, NULL, '2026-03-27 17:04:27'),

(10160, 7031, 2, 90.00, 6081, NULL, NULL, '2026-03-27 16:48:28'),

(10161, 7011, 4, 180.00, 6082, NULL, NULL, '2026-03-28 13:55:00'),

(10162, 7024, 5, 415.00, 6082, 9015, NULL, '2026-03-28 17:13:01'),

(10163, 7027, 4, 3100.00, 6082, NULL, NULL, '2026-03-28 12:20:02'),

(10164, 7021, 3, 52.00, 6082, NULL, NULL, '2026-03-28 12:37:03'),

(10165, 7002, 4, 35.00, 6082, 9000, NULL, '2026-03-28 11:28:04'),

(10166, 7031, 2, 90.00, 6082, NULL, NULL, '2026-03-28 15:23:05'),

(10167, 7006, 2, 110.00, 6082, NULL, NULL, '2026-03-28 16:05:06'),

(10168, 7011, 4, 180.00, 6082, NULL, NULL, '2026-03-28 11:29:07'),

(10169, 7033, 2, 270.00, 6082, NULL, NULL, '2026-03-28 11:12:08'),

(10170, 7006, 5, 110.00, 6082, NULL, NULL, '2026-03-28 16:46:09'),

(10171, 7023, 2, 470.00, 6082, NULL, NULL, '2026-03-28 13:01:10'),

(10172, 7016, 3, 33.00, 6082, 9004, NULL, '2026-03-28 11:56:11'),

(10173, 7009, 2, 480.00, 6082, NULL, NULL, '2026-03-28 15:43:12'),

(10174, 7027, 5, 3100.00, 6082, NULL, NULL, '2026-03-28 12:04:13'),

(10175, 7026, 2, 8200.00, 6082, 9016, NULL, '2026-03-28 10:27:14'),

(10176, 7001, 2, 30.00, 6082, 9000, NULL, '2026-03-28 16:58:15'),

(10177, 7018, 4, 58.00, 6082, NULL, NULL, '2026-03-28 10:46:16'),

(10178, 7001, 5, 30.00, 6082, 9000, NULL, '2026-03-28 11:46:17'),

(10179, 7020, 1, 105.00, 6082, NULL, NULL, '2026-03-28 18:06:18'),

(10180, 7012, 4, 8500.00, 6082, NULL, NULL, '2026-03-28 15:01:19'),

(10181, 7009, 1, 480.00, 6082, NULL, NULL, '2026-03-28 09:48:20'),

(10182, 7030, 1, 125.00, 6082, NULL, NULL, '2026-03-28 11:15:21'),

(10183, 7013, 1, 3200.00, 6082, NULL, NULL, '2026-03-28 13:09:22'),

(10184, 7032, 5, 58.00, 6082, NULL, NULL, '2026-03-28 09:50:23'),

(10185, 7003, 1, 120.00, 6082, 9001, NULL, '2026-03-28 10:34:24'),

(10186, 7001, 3, 30.00, 6082, 9000, NULL, '2026-03-28 10:12:25'),

(10187, 7011, 2, 180.00, 6082, NULL, NULL, '2026-03-28 16:48:26'),

(10188, 7005, 5, 85.00, 6083, NULL, NULL, '2026-03-29 13:22:00'),

(10189, 7021, 1, 52.00, 6083, NULL, NULL, '2026-03-29 13:58:01'),

(10190, 7015, 4, 28.00, 6083, NULL, NULL, '2026-03-29 14:59:02'),

(10191, 7033, 3, 270.00, 6083, NULL, NULL, '2026-03-29 10:50:03'),

(10192, 7014, 1, 42.00, 6083, NULL, NULL, '2026-03-29 11:49:04'),

(10193, 7011, 2, 180.00, 6083, NULL, NULL, '2026-03-29 14:09:05'),

(10194, 7002, 4, 35.00, 6083, 9000, NULL, '2026-03-29 16:46:06'),

(10195, 7004, 4, 60.00, 6083, 9001, NULL, '2026-03-29 10:07:07'),

(10196, 7000, 5, 40.00, 6083, 9000, NULL, '2026-03-29 15:46:08'),

(10197, 7013, 3, 3200.00, 6083, NULL, NULL, '2026-03-29 11:05:09'),

(10198, 7033, 3, 270.00, 6083, NULL, NULL, '2026-03-29 11:11:10'),

(10199, 7027, 4, 3100.00, 6083, NULL, NULL, '2026-03-29 14:20:11'),

(10200, 7002, 4, 35.00, 6083, 9000, NULL, '2026-03-29 15:30:12'),

(10201, 7003, 4, 120.00, 6083, 9001, NULL, '2026-03-29 18:50:13'),

(10202, 7011, 3, 180.00, 6083, NULL, NULL, '2026-03-29 11:51:14'),

(10203, 7027, 2, 3100.00, 6083, NULL, NULL, '2026-03-29 15:26:15'),

(10204, 7028, 5, 52000.00, 6083, NULL, NULL, '2026-03-29 16:34:16'),

(10205, 7032, 5, 58.00, 6083, NULL, NULL, '2026-03-29 16:34:17'),

(10206, 7001, 5, 30.00, 6083, 9000, NULL, '2026-03-29 12:24:18'),

(10207, 7017, 1, 115.00, 6083, NULL, NULL, '2026-03-29 18:45:19'),

(10208, 7007, 4, 55.00, 6083, NULL, NULL, '2026-03-29 17:36:20'),

(10209, 7019, 2, 88.00, 6083, NULL, NULL, '2026-03-29 10:15:21'),

(10210, 7000, 3, 40.00, 6083, 9000, NULL, '2026-03-29 09:13:22'),

(10211, 7004, 1, 60.00, 6083, 9001, NULL, '2026-03-29 14:35:23'),

(10212, 7008, 4, 250.00, 6084, NULL, NULL, '2026-03-30 09:18:00'),

(10213, 7035, 1, 185.00, 6084, NULL, NULL, '2026-03-30 11:03:01'),

(10214, 7034, 1, 45.00, 6084, NULL, NULL, '2026-03-30 18:48:02'),

(10215, 7024, 2, 415.00, 6084, 9015, NULL, '2026-03-30 17:10:03'),

(10216, 7035, 1, 185.00, 6084, NULL, NULL, '2026-03-30 15:53:04'),

(10217, 7005, 4, 85.00, 6084, NULL, NULL, '2026-03-30 16:35:05'),

(10218, 7025, 3, 175.00, 6084, NULL, NULL, '2026-03-30 18:32:06'),

(10219, 7006, 3, 110.00, 6084, NULL, NULL, '2026-03-30 12:27:07'),

(10220, 7027, 2, 3100.00, 6084, NULL, NULL, '2026-03-30 13:05:08'),

(10221, 7011, 5, 180.00, 6084, NULL, NULL, '2026-03-30 15:08:09'),

(10222, 7015, 2, 28.00, 6084, NULL, NULL, '2026-03-30 15:39:10'),

(10223, 7001, 1, 30.00, 6084, 9000, NULL, '2026-03-30 12:25:11'),

(10224, 7033, 2, 270.00, 6084, NULL, NULL, '2026-03-30 17:38:12'),

(10225, 7027, 1, 3100.00, 6084, NULL, NULL, '2026-03-30 16:30:13'),

(10226, 7002, 3, 35.00, 6084, 9000, NULL, '2026-03-30 15:52:14'),

(10227, 7024, 4, 415.00, 6084, 9015, NULL, '2026-03-30 11:03:15'),

(10228, 7024, 3, 415.00, 6084, 9015, NULL, '2026-03-30 15:12:16'),

(10229, 7007, 3, 55.00, 6084, NULL, NULL, '2026-03-30 10:06:17'),

(10230, 7031, 1, 90.00, 6084, NULL, NULL, '2026-03-30 14:38:18'),

(10231, 7024, 3, 415.00, 6084, 9015, NULL, '2026-03-30 09:15:19'),

(10232, 7000, 3, 40.00, 6084, 9000, NULL, '2026-03-30 11:34:20'),

(10233, 7002, 1, 35.00, 6084, 9000, NULL, '2026-03-30 10:13:21'),

(10234, 7015, 5, 28.00, 6084, NULL, NULL, '2026-03-30 09:48:22'),

(10235, 7007, 3, 55.00, 6085, NULL, NULL, '2026-03-31 13:23:00'),

(10236, 7016, 5, 33.00, 6085, 9004, NULL, '2026-03-31 15:02:01'),

(10237, 7030, 4, 125.00, 6085, NULL, NULL, '2026-03-31 12:13:02'),

(10238, 7000, 5, 40.00, 6085, 9000, NULL, '2026-03-31 18:04:03'),

(10239, 7028, 2, 52000.00, 6085, NULL, NULL, '2026-03-31 18:40:04'),

(10240, 7024, 4, 415.00, 6085, 9015, NULL, '2026-03-31 10:51:05'),

(10241, 7035, 1, 185.00, 6085, NULL, NULL, '2026-03-31 11:49:06'),

(10242, 7013, 3, 3200.00, 6085, NULL, NULL, '2026-03-31 17:55:07'),

(10243, 7007, 1, 55.00, 6085, NULL, NULL, '2026-03-31 16:06:08'),

(10244, 7017, 4, 115.00, 6085, NULL, NULL, '2026-03-31 14:10:09'),

(10245, 7026, 3, 8200.00, 6085, 9016, NULL, '2026-03-31 11:04:10'),

(10246, 7014, 3, 42.00, 6085, NULL, NULL, '2026-03-31 18:23:11'),

(10247, 7017, 3, 115.00, 6085, NULL, NULL, '2026-03-31 10:04:12'),

(10248, 7005, 2, 85.00, 6085, NULL, NULL, '2026-03-31 16:16:13'),

(10249, 7028, 4, 52000.00, 6085, NULL, NULL, '2026-03-31 13:48:14'),

(10250, 7002, 4, 35.00, 6085, 9000, NULL, '2026-03-31 11:07:15'),

(10251, 7010, 5, 420.00, 6085, NULL, NULL, '2026-03-31 16:02:16'),

(10252, 7004, 3, 60.00, 6085, 9001, NULL, '2026-03-31 13:25:17'),

(10253, 7004, 4, 60.00, 6085, 9001, NULL, '2026-03-31 18:58:18'),

(10254, 7034, 2, 45.00, 6085, NULL, NULL, '2026-03-31 16:23:19'),

(10255, 7000, 5, 40.00, 6085, 9000, NULL, '2026-03-31 18:20:20'),

(10256, 7009, 3, 480.00, 6085, NULL, NULL, '2026-03-31 10:43:21'),

(10257, 7029, 4, 12000.00, 6085, NULL, NULL, '2026-03-31 17:28:22'),

(10258, 7012, 3, 8500.00, 6085, NULL, NULL, '2026-03-31 09:39:23'),

(10259, 7027, 1, 3100.00, 6085, NULL, NULL, '2026-03-31 12:44:24'),

(10260, 7010, 3, 420.00, 6086, 9003, NULL, '2026-04-01 11:53:00'),

(10261, 7013, 1, 3200.00, 6086, NULL, NULL, '2026-04-01 10:57:01'),

(10262, 7017, 4, 115.00, 6086, NULL, NULL, '2026-04-01 14:48:02'),

(10263, 7028, 3, 52000.00, 6086, 9009, NULL, '2026-04-01 11:12:03'),

(10264, 7001, 3, 30.00, 6086, 9013, NULL, '2026-04-01 15:30:04'),

(10265, 7010, 4, 420.00, 6086, 9003, NULL, '2026-04-01 17:44:05'),

(10266, 7013, 2, 3200.00, 6086, NULL, NULL, '2026-04-01 15:22:06'),

(10267, 7028, 5, 52000.00, 6086, 9009, NULL, '2026-04-01 15:52:07'),

(10268, 7003, 1, 120.00, 6086, NULL, NULL, '2026-04-01 17:50:08'),

(10269, 7009, 5, 480.00, 6086, 9003, NULL, '2026-04-01 12:04:09'),

(10270, 7024, 5, 415.00, 6086, NULL, NULL, '2026-04-01 18:09:10'),

(10271, 7013, 3, 3200.00, 6086, NULL, NULL, '2026-04-01 14:00:11'),

(10272, 7017, 2, 115.00, 6086, NULL, NULL, '2026-04-01 16:59:12'),

(10273, 7009, 2, 480.00, 6086, 9003, NULL, '2026-04-01 16:55:13'),

(10274, 7010, 3, 420.00, 6086, 9003, NULL, '2026-04-01 10:50:14'),

(10275, 7011, 4, 180.00, 6086, NULL, NULL, '2026-04-01 13:33:15'),

(10276, 7021, 1, 52.00, 6086, 9006, NULL, '2026-04-01 16:53:16'),

(10277, 7012, 2, 8500.00, 6086, NULL, NULL, '2026-04-01 16:40:17'),

(10278, 7006, 5, 110.00, 6086, 9002, NULL, '2026-04-01 10:02:18'),

(10279, 7025, 2, 175.00, 6086, NULL, NULL, '2026-04-01 12:26:19'),

(10280, 7016, 5, 33.00, 6086, NULL, NULL, '2026-04-01 11:38:20'),

(10281, 7001, 4, 30.00, 6086, 9013, NULL, '2026-04-01 12:22:21'),

(10282, 7031, 2, 90.00, 6086, NULL, NULL, '2026-04-01 12:43:22'),

(10283, 7028, 5, 52000.00, 6086, 9009, NULL, '2026-04-01 09:23:23'),

(10284, 7001, 3, 30.00, 6086, 9013, NULL, '2026-04-01 09:19:24'),

(10285, 7008, 3, 250.00, 6086, NULL, NULL, '2026-04-01 17:52:25'),

(10286, 7002, 1, 35.00, 6086, 9013, NULL, '2026-04-01 16:41:26'),

(10287, 7022, 4, 260.00, 6086, 9006, NULL, '2026-04-01 15:26:27'),

(10288, 7003, 3, 120.00, 6086, NULL, NULL, '2026-04-01 14:53:28'),

(10289, 7035, 5, 185.00, 6086, NULL, NULL, '2026-04-01 15:33:29'),

(10290, 7030, 3, 125.00, 6087, NULL, NULL, '2026-04-02 11:36:00'),

(10291, 7020, 4, 105.00, 6087, 9005, NULL, '2026-04-02 12:35:01'),

(10292, 7034, 4, 45.00, 6087, NULL, NULL, '2026-04-02 12:39:02'),

(10293, 7009, 4, 480.00, 6087, 9003, NULL, '2026-04-02 09:51:03'),

(10294, 7006, 5, 110.00, 6087, 9002, NULL, '2026-04-02 15:08:04'),

(10295, 7007, 4, 55.00, 6087, NULL, NULL, '2026-04-02 11:25:05'),

(10296, 7018, 3, 58.00, 6087, NULL, NULL, '2026-04-02 17:10:06'),

(10297, 7031, 4, 90.00, 6087, NULL, NULL, '2026-04-02 12:06:07'),

(10298, 7017, 2, 115.00, 6087, NULL, NULL, '2026-04-02 17:07:08'),

(10299, 7031, 5, 90.00, 6087, NULL, NULL, '2026-04-02 15:53:09'),

(10300, 7021, 3, 52.00, 6087, 9006, NULL, '2026-04-02 17:10:10'),

(10301, 7018, 3, 58.00, 6087, NULL, NULL, '2026-04-02 12:05:11'),

(10302, 7010, 1, 420.00, 6087, 9003, NULL, '2026-04-02 09:27:12'),

(10303, 7029, 1, 12000.00, 6087, 9007, NULL, '2026-04-02 18:09:13'),

(10304, 7032, 1, 58.00, 6087, NULL, NULL, '2026-04-02 18:45:14'),

(10305, 7021, 5, 52.00, 6087, 9006, NULL, '2026-04-02 10:36:15'),

(10306, 7022, 4, 260.00, 6087, 9006, NULL, '2026-04-02 09:47:16'),

(10307, 7003, 2, 120.00, 6087, NULL, NULL, '2026-04-02 16:40:17'),

(10308, 7022, 3, 260.00, 6087, 9006, NULL, '2026-04-02 11:15:18'),

(10309, 7007, 2, 55.00, 6087, NULL, NULL, '2026-04-02 13:12:19'),

(10310, 7010, 5, 420.00, 6087, 9003, NULL, '2026-04-02 12:46:20'),

(10311, 7001, 4, 30.00, 6087, 9013, NULL, '2026-04-02 13:42:21'),

(10312, 7024, 1, 415.00, 6087, NULL, NULL, '2026-04-02 13:05:22'),

(10313, 7024, 2, 415.00, 6087, NULL, NULL, '2026-04-02 09:40:23'),

(10314, 7001, 5, 30.00, 6087, 9013, NULL, '2026-04-02 10:07:24'),

(10315, 7027, 4, 3100.00, 6087, 9008, NULL, '2026-04-02 18:07:25'),

(10316, 7025, 1, 175.00, 6087, NULL, NULL, '2026-04-02 11:18:26'),

(10317, 7028, 3, 52000.00, 6087, 9009, NULL, '2026-04-02 11:05:27'),

(10318, 7002, 1, 35.00, 6087, 9013, NULL, '2026-04-02 16:54:28'),

(10319, 7004, 3, 60.00, 6087, NULL, NULL, '2026-04-02 12:25:29'),

(10320, 7011, 1, 180.00, 6087, NULL, NULL, '2026-04-02 16:50:30'),

(10321, 7022, 5, 260.00, 6088, 9006, NULL, '2026-04-03 14:23:00'),

(10322, 7029, 1, 12000.00, 6088, 9007, NULL, '2026-04-03 16:10:01'),

(10323, 7001, 1, 30.00, 6088, 9013, NULL, '2026-04-03 17:16:02'),

(10324, 7034, 5, 45.00, 6088, NULL, NULL, '2026-04-03 15:18:03'),

(10325, 7020, 5, 105.00, 6088, 9005, NULL, '2026-04-03 17:22:04'),

(10326, 7029, 4, 12000.00, 6088, 9007, NULL, '2026-04-03 09:07:05'),

(10327, 7003, 2, 120.00, 6088, NULL, NULL, '2026-04-03 14:27:06'),

(10328, 7011, 2, 180.00, 6088, NULL, NULL, '2026-04-03 14:15:07'),

(10329, 7006, 1, 110.00, 6088, 9002, NULL, '2026-04-03 12:42:08'),

(10330, 7018, 3, 58.00, 6088, NULL, NULL, '2026-04-03 14:09:09'),

(10331, 7017, 3, 115.00, 6088, NULL, NULL, '2026-04-03 10:00:10'),

(10332, 7029, 3, 12000.00, 6088, 9007, NULL, '2026-04-03 09:45:11'),

(10333, 7017, 3, 115.00, 6088, NULL, NULL, '2026-04-03 12:29:12'),

(10334, 7002, 5, 35.00, 6088, 9013, NULL, '2026-04-03 14:57:13'),

(10335, 7021, 2, 52.00, 6088, 9006, NULL, '2026-04-03 17:04:14'),

(10336, 7008, 4, 250.00, 6088, NULL, NULL, '2026-04-03 13:38:15'),

(10337, 7033, 2, 270.00, 6088, NULL, NULL, '2026-04-03 17:13:16'),

(10338, 7002, 1, 35.00, 6088, 9013, NULL, '2026-04-03 17:17:17'),

(10339, 7030, 5, 125.00, 6088, NULL, NULL, '2026-04-03 10:36:18'),

(10340, 7017, 4, 115.00, 6088, NULL, NULL, '2026-04-03 15:20:19'),

(10341, 7009, 3, 480.00, 6088, 9003, NULL, '2026-04-03 12:12:20'),

(10342, 7012, 1, 8500.00, 6088, NULL, NULL, '2026-04-03 16:31:21'),

(10343, 7034, 1, 45.00, 6088, NULL, NULL, '2026-04-03 13:26:22'),

(10344, 7035, 1, 185.00, 6088, NULL, NULL, '2026-04-03 10:28:23'),

(10345, 7011, 2, 180.00, 6088, NULL, NULL, '2026-04-03 18:20:24'),

(10346, 7011, 5, 180.00, 6088, NULL, NULL, '2026-04-03 15:15:25'),

(10347, 7028, 5, 52000.00, 6088, 9009, NULL, '2026-04-03 09:18:26'),

(10348, 7000, 1, 40.00, 6088, 9013, NULL, '2026-04-03 18:00:27'),

(10349, 7027, 4, 3100.00, 6088, 9008, NULL, '2026-04-03 13:08:28'),

(10350, 7000, 4, 40.00, 6088, 9013, NULL, '2026-04-03 09:57:29'),

(10351, 7023, 5, 470.00, 6088, NULL, NULL, '2026-04-03 17:02:30'),

(10352, 7007, 3, 55.00, 6088, NULL, NULL, '2026-04-03 09:04:31'),

(10353, 7030, 4, 125.00, 6088, NULL, NULL, '2026-04-03 10:53:32'),

(10354, 7013, 4, 3200.00, 6088, NULL, NULL, '2026-04-03 13:17:33'),

(10355, 7008, 3, 250.00, 6088, NULL, NULL, '2026-04-03 14:25:34'),

(10356, 7003, 1, 120.00, 6088, NULL, NULL, '2026-04-03 17:49:35'),

(10357, 7009, 2, 480.00, 6089, 9003, NULL, '2026-04-04 10:16:00'),

(10358, 7013, 3, 3200.00, 6089, NULL, NULL, '2026-04-04 10:22:01'),

(10359, 7022, 5, 260.00, 6089, 9006, NULL, '2026-04-04 12:42:02'),

(10360, 7010, 2, 420.00, 6089, 9003, NULL, '2026-04-04 10:04:03'),

(10361, 7012, 4, 8500.00, 6089, NULL, NULL, '2026-04-04 09:13:04'),

(10362, 7001, 1, 30.00, 6089, 9013, NULL, '2026-04-04 12:29:05'),

(10363, 7008, 4, 250.00, 6089, NULL, NULL, '2026-04-04 12:31:06'),

(10364, 7035, 1, 185.00, 6089, NULL, NULL, '2026-04-04 14:13:07'),

(10365, 7031, 5, 90.00, 6089, NULL, NULL, '2026-04-04 17:32:08'),

(10366, 7022, 3, 260.00, 6089, 9006, NULL, '2026-04-04 13:45:09'),

(10367, 7021, 4, 52.00, 6089, 9006, NULL, '2026-04-04 11:54:10'),

(10368, 7011, 5, 180.00, 6089, NULL, NULL, '2026-04-04 10:58:11'),

(10369, 7009, 2, 480.00, 6089, 9003, NULL, '2026-04-04 12:58:12'),

(10370, 7000, 3, 40.00, 6089, 9013, NULL, '2026-04-04 15:28:13'),

(10371, 7034, 5, 45.00, 6089, NULL, NULL, '2026-04-04 17:12:14'),

(10372, 7033, 4, 270.00, 6089, NULL, NULL, '2026-04-04 12:04:15'),

(10373, 7000, 3, 40.00, 6089, 9013, NULL, '2026-04-04 15:10:16'),

(10374, 7034, 3, 45.00, 6089, NULL, NULL, '2026-04-04 18:41:17'),

(10375, 7027, 1, 3100.00, 6089, 9008, NULL, '2026-04-04 11:29:18'),

(10376, 7010, 1, 420.00, 6089, 9003, NULL, '2026-04-04 10:15:19'),

(10377, 7014, 1, 42.00, 6089, NULL, NULL, '2026-04-04 16:11:20'),

(10378, 7029, 3, 12000.00, 6089, 9007, NULL, '2026-04-04 09:30:21'),

(10379, 7001, 5, 30.00, 6089, 9013, NULL, '2026-04-04 16:22:22'),

(10380, 7033, 3, 270.00, 6089, NULL, NULL, '2026-04-04 10:59:23'),

(10381, 7000, 5, 40.00, 6089, 9013, NULL, '2026-04-04 10:22:24'),

(10382, 7006, 4, 110.00, 6089, 9002, NULL, '2026-04-04 12:09:25'),

(10383, 7004, 4, 60.00, 6089, NULL, NULL, '2026-04-04 17:27:26'),

(10384, 7007, 5, 55.00, 6089, NULL, NULL, '2026-04-04 14:03:27'),

(10385, 7033, 4, 270.00, 6089, NULL, NULL, '2026-04-04 13:23:28'),

(10386, 7000, 1, 40.00, 6090, 9013, NULL, '2026-04-05 09:36:00'),

(10387, 7015, 3, 28.00, 6090, NULL, NULL, '2026-04-05 12:33:01'),

(10388, 7019, 5, 88.00, 6090, 9011, NULL, '2026-04-05 11:48:02'),

(10389, 7017, 2, 115.00, 6090, NULL, NULL, '2026-04-05 10:06:03'),

(10390, 7010, 3, 420.00, 6090, 9003, NULL, '2026-04-05 14:28:04'),

(10391, 7005, 4, 85.00, 6090, 9002, NULL, '2026-04-05 14:34:05'),

(10392, 7030, 3, 125.00, 6090, NULL, NULL, '2026-04-05 16:16:06'),

(10393, 7010, 3, 420.00, 6090, 9003, NULL, '2026-04-05 16:00:07'),

(10394, 7007, 3, 55.00, 6090, NULL, NULL, '2026-04-05 13:45:08'),

(10395, 7021, 3, 52.00, 6090, 9006, NULL, '2026-04-05 17:49:09'),

(10396, 7011, 5, 180.00, 6090, NULL, NULL, '2026-04-05 16:07:10'),

(10397, 7024, 3, 415.00, 6090, NULL, NULL, '2026-04-05 17:46:11'),

(10398, 7014, 1, 42.00, 6090, NULL, NULL, '2026-04-05 11:26:12'),

(10399, 7010, 2, 420.00, 6090, 9003, NULL, '2026-04-05 11:22:13'),

(10400, 7033, 4, 270.00, 6090, NULL, NULL, '2026-04-05 09:15:14'),

(10401, 7022, 5, 260.00, 6090, 9006, NULL, '2026-04-05 15:23:15'),

(10402, 7011, 2, 180.00, 6090, NULL, NULL, '2026-04-05 10:12:16'),

(10403, 7013, 4, 3200.00, 6090, NULL, NULL, '2026-04-05 10:17:17'),

(10404, 7012, 5, 8500.00, 6090, NULL, NULL, '2026-04-05 16:56:18'),

(10405, 7000, 5, 40.00, 6090, 9013, NULL, '2026-04-05 11:16:19'),

(10406, 7004, 3, 60.00, 6090, NULL, NULL, '2026-04-05 14:25:20'),

(10407, 7022, 5, 260.00, 6090, 9006, NULL, '2026-04-05 15:17:21'),

(10408, 7020, 3, 105.00, 6090, 9005, NULL, '2026-04-05 12:02:22'),

(10409, 7005, 5, 85.00, 6090, 9002, NULL, '2026-04-05 17:44:23'),

(10410, 7023, 3, 470.00, 6090, NULL, NULL, '2026-04-05 18:07:24'),

(10411, 7031, 4, 90.00, 6090, NULL, NULL, '2026-04-05 16:36:25'),

(10412, 7025, 3, 175.00, 6090, NULL, NULL, '2026-04-05 13:07:26'),

(10413, 7006, 1, 110.00, 6090, 9002, NULL, '2026-04-05 16:59:27'),

(10414, 7007, 2, 55.00, 6090, NULL, NULL, '2026-04-05 16:43:28'),

(10415, 7029, 2, 12000.00, 6090, 9007, NULL, '2026-04-05 17:18:29'),

(10416, 7019, 5, 88.00, 6090, 9011, NULL, '2026-04-05 17:42:30'),

(10417, 7004, 2, 60.00, 6090, NULL, NULL, '2026-04-05 13:31:31'),

(10418, 7030, 3, 125.00, 6090, NULL, NULL, '2026-04-05 10:51:32'),

(10419, 7030, 3, 125.00, 6090, NULL, NULL, '2026-04-05 09:29:33'),

(10420, 7012, 2, 8500.00, 6091, NULL, NULL, '2026-04-06 18:32:00'),

(10421, 7030, 3, 125.00, 6091, NULL, NULL, '2026-04-06 11:39:01'),

(10422, 7000, 5, 40.00, 6091, 9013, NULL, '2026-04-06 18:56:02'),

(10423, 7019, 3, 88.00, 6091, 9011, NULL, '2026-04-06 09:48:03'),

(10424, 7016, 4, 33.00, 6091, NULL, NULL, '2026-04-06 11:25:04'),

(10425, 7025, 1, 175.00, 6091, NULL, NULL, '2026-04-06 16:51:05'),

(10426, 7008, 5, 250.00, 6091, NULL, NULL, '2026-04-06 16:53:06'),

(10427, 7026, 1, 8200.00, 6091, 9007, NULL, '2026-04-06 10:03:07'),

(10428, 7001, 3, 30.00, 6091, 9013, NULL, '2026-04-06 10:21:08'),

(10429, 7015, 5, 28.00, 6091, NULL, NULL, '2026-04-06 10:52:09'),

(10430, 7012, 3, 8500.00, 6091, NULL, NULL, '2026-04-06 18:30:10'),

(10431, 7015, 3, 28.00, 6091, NULL, NULL, '2026-04-06 09:07:11'),

(10432, 7028, 5, 52000.00, 6091, 9009, NULL, '2026-04-06 17:47:12'),

(10433, 7002, 1, 35.00, 6091, 9013, NULL, '2026-04-06 12:33:13'),

(10434, 7033, 2, 270.00, 6091, NULL, NULL, '2026-04-06 17:47:14'),

(10435, 7031, 4, 90.00, 6091, NULL, NULL, '2026-04-06 11:14:15'),

(10436, 7020, 2, 105.00, 6091, 9005, NULL, '2026-04-06 13:40:16'),

(10437, 7023, 3, 470.00, 6091, NULL, NULL, '2026-04-06 09:51:17'),

(10438, 7029, 4, 12000.00, 6091, 9007, NULL, '2026-04-06 18:44:18'),

(10439, 7034, 2, 45.00, 6091, NULL, NULL, '2026-04-06 10:04:19'),

(10440, 7016, 1, 33.00, 6091, NULL, NULL, '2026-04-06 11:38:20'),

(10441, 7027, 1, 3100.00, 6091, 9008, NULL, '2026-04-06 17:06:21'),

(10442, 7009, 2, 480.00, 6091, 9003, NULL, '2026-04-06 12:06:22'),

(10443, 7022, 4, 260.00, 6091, 9006, NULL, '2026-04-06 09:53:23'),

(10444, 7031, 5, 90.00, 6091, NULL, NULL, '2026-04-06 16:25:24'),

(10445, 7033, 1, 270.00, 6091, NULL, NULL, '2026-04-06 10:19:25'),

(10446, 7034, 4, 45.00, 6091, NULL, NULL, '2026-04-06 16:11:26'),

(10447, 7002, 2, 35.00, 6091, 9013, NULL, '2026-04-06 17:16:27'),

(10448, 7034, 5, 45.00, 6091, NULL, NULL, '2026-04-06 16:54:28'),

(10449, 7013, 5, 3200.00, 6091, NULL, NULL, '2026-04-06 10:27:29'),

(10450, 7019, 2, 88.00, 6091, 9011, NULL, '2026-04-06 09:11:30'),

(10451, 7000, 2, 40.00, 6091, 9013, NULL, '2026-04-06 12:10:31'),

(10452, 7007, 5, 55.00, 6091, NULL, NULL, '2026-04-06 17:12:32'),

(10453, 7003, 4, 120.00, 6091, NULL, NULL, '2026-04-06 16:18:33'),

(10454, 7029, 3, 12000.00, 6091, 9007, NULL, '2026-04-06 10:37:34'),

(10455, 7033, 4, 270.00, 6091, NULL, NULL, '2026-04-06 14:42:35'),

(10456, 7006, 4, 110.00, 6092, 9002, NULL, '2026-04-07 16:20:00'),

(10457, 7028, 2, 52000.00, 6092, 9009, NULL, '2026-04-07 12:06:01'),

(10458, 7010, 2, 420.00, 6092, 9003, NULL, '2026-04-07 15:48:02'),

(10459, 7033, 4, 270.00, 6092, NULL, NULL, '2026-04-07 10:03:03'),

(10460, 7000, 5, 40.00, 6092, 9013, NULL, '2026-04-07 13:07:04'),

(10461, 7017, 1, 115.00, 6092, NULL, NULL, '2026-04-07 10:28:05'),

(10462, 7010, 3, 420.00, 6092, 9003, NULL, '2026-04-07 18:40:06'),

(10463, 7027, 1, 3100.00, 6092, 9008, NULL, '2026-04-07 11:20:07'),

(10464, 7020, 1, 105.00, 6092, 9005, NULL, '2026-04-07 16:24:08'),

(10465, 7033, 2, 270.00, 6092, NULL, NULL, '2026-04-07 18:35:09'),

(10466, 7002, 2, 35.00, 6092, 9013, NULL, '2026-04-07 12:16:10'),

(10467, 7024, 4, 415.00, 6092, NULL, NULL, '2026-04-07 16:43:11'),

(10468, 7008, 3, 250.00, 6092, NULL, NULL, '2026-04-07 12:12:12'),

(10469, 7028, 2, 52000.00, 6092, 9009, NULL, '2026-04-07 15:52:13'),

(10470, 7018, 5, 58.00, 6092, NULL, NULL, '2026-04-07 12:05:14'),

(10471, 7016, 5, 33.00, 6092, NULL, NULL, '2026-04-07 09:40:15'),

(10472, 7003, 1, 120.00, 6092, NULL, NULL, '2026-04-07 12:02:16'),

(10473, 7009, 2, 480.00, 6092, 9003, NULL, '2026-04-07 09:23:17'),

(10474, 7018, 4, 58.00, 6092, NULL, NULL, '2026-04-07 18:34:18'),

(10475, 7017, 1, 115.00, 6092, NULL, NULL, '2026-04-07 14:11:19'),

(10476, 7016, 5, 33.00, 6092, NULL, NULL, '2026-04-07 16:12:20'),

(10477, 7011, 2, 180.00, 6092, NULL, NULL, '2026-04-07 18:52:21'),

(10478, 7002, 4, 35.00, 6092, 9013, NULL, '2026-04-07 17:22:22'),

(10479, 7009, 3, 480.00, 6092, 9003, NULL, '2026-04-07 18:57:23'),

(10480, 7021, 5, 52.00, 6092, 9006, NULL, '2026-04-07 11:51:24'),

(10481, 7033, 1, 270.00, 6092, NULL, NULL, '2026-04-07 16:27:25'),

(10482, 7008, 4, 250.00, 6092, NULL, NULL, '2026-04-07 10:36:26'),

(10483, 7008, 1, 250.00, 6092, NULL, NULL, '2026-04-07 11:50:27'),

(10484, 7021, 5, 52.00, 6092, 9006, NULL, '2026-04-07 13:06:28'),

(10485, 7001, 1, 30.00, 6092, 9013, NULL, '2026-04-07 16:14:29'),

(10486, 7030, 5, 125.00, 6093, NULL, NULL, '2026-04-08 16:03:00'),

(10487, 7021, 4, 52.00, 6093, 9006, NULL, '2026-04-08 15:44:01'),

(10488, 7004, 2, 60.00, 6093, NULL, NULL, '2026-04-08 15:44:02'),

(10489, 7020, 4, 105.00, 6093, 9005, NULL, '2026-04-08 17:08:03'),

(10490, 7021, 1, 52.00, 6093, 9006, NULL, '2026-04-08 16:07:04'),

(10491, 7034, 5, 45.00, 6093, NULL, NULL, '2026-04-08 14:22:05'),

(10492, 7019, 2, 88.00, 6093, 9011, NULL, '2026-04-08 14:27:06'),

(10493, 7003, 1, 120.00, 6093, NULL, NULL, '2026-04-08 12:14:07'),

(10494, 7000, 1, 40.00, 6093, 9013, NULL, '2026-04-08 18:00:08'),

(10495, 7011, 2, 180.00, 6093, NULL, NULL, '2026-04-08 15:47:09'),

(10496, 7004, 5, 60.00, 6093, NULL, NULL, '2026-04-08 18:02:10'),

(10497, 7033, 1, 270.00, 6093, NULL, NULL, '2026-04-08 12:52:11'),

(10498, 7028, 1, 52000.00, 6093, 9009, NULL, '2026-04-08 10:03:12'),

(10499, 7009, 2, 480.00, 6093, 9003, NULL, '2026-04-08 16:11:13'),

(10500, 7005, 3, 85.00, 6093, 9002, NULL, '2026-04-08 09:20:14'),

(10501, 7002, 3, 35.00, 6093, 9013, NULL, '2026-04-08 18:41:15'),

(10502, 7033, 2, 270.00, 6093, NULL, NULL, '2026-04-08 13:08:16'),

(10503, 7032, 5, 58.00, 6093, NULL, NULL, '2026-04-08 15:30:17'),

(10504, 7024, 1, 415.00, 6093, NULL, NULL, '2026-04-08 10:04:18'),

(10505, 7027, 3, 3100.00, 6093, 9008, NULL, '2026-04-08 17:13:19'),

(10506, 7027, 4, 3100.00, 6093, 9008, NULL, '2026-04-08 14:57:20'),

(10507, 7006, 2, 110.00, 6093, 9002, NULL, '2026-04-08 16:45:21'),

(10508, 7009, 3, 480.00, 6093, 9003, NULL, '2026-04-08 14:49:22'),

(10509, 7018, 5, 58.00, 6093, NULL, NULL, '2026-04-08 13:55:23'),

(10510, 7023, 2, 470.00, 6093, NULL, NULL, '2026-04-08 17:57:24'),

(10511, 7034, 3, 45.00, 6093, NULL, NULL, '2026-04-08 14:44:25'),

(10512, 7013, 5, 3200.00, 6093, NULL, NULL, '2026-04-08 17:06:26'),

(10513, 7011, 1, 180.00, 6093, NULL, NULL, '2026-04-08 14:57:27'),

(10514, 7035, 4, 185.00, 6093, NULL, NULL, '2026-04-08 18:31:28'),

(10515, 7006, 3, 110.00, 6093, 9002, NULL, '2026-04-08 10:13:29'),

(10516, 7017, 2, 115.00, 6093, NULL, NULL, '2026-04-08 17:14:30'),

(10517, 7015, 3, 28.00, 6093, NULL, NULL, '2026-04-08 17:13:31'),

(10518, 7006, 1, 110.00, 6093, 9002, NULL, '2026-04-08 14:46:32'),

(10519, 7015, 3, 28.00, 6094, NULL, NULL, '2026-04-09 18:00:00'),

(10520, 7016, 1, 33.00, 6094, NULL, NULL, '2026-04-09 13:36:01'),

(10521, 7019, 3, 88.00, 6094, 9011, NULL, '2026-04-09 13:54:02'),

(10522, 7001, 2, 30.00, 6094, 9013, NULL, '2026-04-09 16:29:03'),

(10523, 7034, 1, 45.00, 6094, NULL, NULL, '2026-04-09 16:00:04'),

(10524, 7014, 4, 42.00, 6094, NULL, NULL, '2026-04-09 09:22:05'),

(10525, 7006, 4, 110.00, 6094, 9002, NULL, '2026-04-09 17:13:06'),

(10526, 7014, 4, 42.00, 6094, NULL, NULL, '2026-04-09 09:37:07'),

(10527, 7013, 1, 3200.00, 6094, NULL, NULL, '2026-04-09 13:57:08'),

(10528, 7011, 5, 180.00, 6094, NULL, NULL, '2026-04-09 17:20:09'),

(10529, 7030, 1, 125.00, 6094, NULL, NULL, '2026-04-09 16:11:10'),

(10530, 7010, 3, 420.00, 6094, 9003, NULL, '2026-04-09 13:16:11'),

(10531, 7030, 4, 125.00, 6094, NULL, NULL, '2026-04-09 11:14:12'),

(10532, 7021, 2, 52.00, 6094, 9006, NULL, '2026-04-09 11:55:13'),

(10533, 7018, 5, 58.00, 6094, NULL, NULL, '2026-04-09 09:14:14'),

(10534, 7003, 1, 120.00, 6094, NULL, NULL, '2026-04-09 09:11:15'),

(10535, 7021, 5, 52.00, 6094, 9006, NULL, '2026-04-09 16:37:16'),

(10536, 7000, 3, 40.00, 6094, 9013, NULL, '2026-04-09 09:35:17'),

(10537, 7027, 2, 3100.00, 6094, 9008, NULL, '2026-04-09 09:45:18'),

(10538, 7023, 3, 470.00, 6094, NULL, NULL, '2026-04-09 13:01:19'),

(10539, 7027, 3, 3100.00, 6094, 9008, NULL, '2026-04-09 17:45:20'),

(10540, 7006, 1, 110.00, 6094, 9002, NULL, '2026-04-09 18:15:21'),

(10541, 7001, 3, 30.00, 6094, 9013, NULL, '2026-04-09 10:04:22'),

(10542, 7008, 5, 250.00, 6094, NULL, NULL, '2026-04-09 16:07:23'),

(10543, 7034, 5, 45.00, 6094, NULL, NULL, '2026-04-09 10:15:24'),

(10544, 7023, 2, 470.00, 6094, NULL, NULL, '2026-04-09 14:36:25'),

(10545, 7032, 3, 58.00, 6094, NULL, NULL, '2026-04-09 15:04:26'),

(10546, 7009, 4, 480.00, 6094, 9003, NULL, '2026-04-09 13:09:27'),

(10547, 7000, 1, 40.00, 6094, 9013, NULL, '2026-04-09 14:38:28'),

(10548, 7016, 3, 33.00, 6094, NULL, NULL, '2026-04-09 14:26:29'),

(10549, 7032, 3, 58.00, 6094, NULL, NULL, '2026-04-09 16:18:30'),

(10550, 7004, 5, 60.00, 6094, NULL, NULL, '2026-04-09 09:10:31'),

(10551, 7033, 3, 270.00, 6094, NULL, NULL, '2026-04-09 09:18:32'),

(10552, 7009, 2, 480.00, 6094, 9003, NULL, '2026-04-09 18:01:33'),

(10553, 7019, 1, 88.00, 6094, 9011, NULL, '2026-04-09 18:13:34'),

(10554, 7011, 2, 180.00, 6095, NULL, NULL, '2026-04-10 16:00:00'),

(10555, 7026, 2, 8200.00, 6095, 9007, NULL, '2026-04-10 10:26:01'),

(10556, 7029, 3, 12000.00, 6095, 9007, NULL, '2026-04-10 17:45:02'),

(10557, 7009, 4, 480.00, 6095, 9003, NULL, '2026-04-10 10:08:03'),

(10558, 7024, 1, 415.00, 6095, NULL, NULL, '2026-04-10 15:01:04'),

(10559, 7029, 2, 12000.00, 6095, 9007, NULL, '2026-04-10 10:08:05'),

(10560, 7035, 5, 185.00, 6095, NULL, NULL, '2026-04-10 17:58:06'),

(10561, 7013, 4, 3200.00, 6095, NULL, NULL, '2026-04-10 15:22:07'),

(10562, 7002, 2, 35.00, 6095, 9013, NULL, '2026-04-10 15:44:08'),

(10563, 7029, 5, 12000.00, 6095, 9007, NULL, '2026-04-10 12:45:09'),

(10564, 7022, 3, 260.00, 6095, 9006, NULL, '2026-04-10 10:21:10'),

(10565, 7011, 3, 180.00, 6095, NULL, NULL, '2026-04-10 18:38:11'),

(10566, 7025, 5, 175.00, 6095, NULL, NULL, '2026-04-10 10:46:12'),

(10567, 7018, 1, 58.00, 6095, NULL, NULL, '2026-04-10 10:47:13'),

(10568, 7020, 3, 105.00, 6095, 9005, NULL, '2026-04-10 16:58:14'),

(10569, 7021, 4, 52.00, 6095, 9006, NULL, '2026-04-10 16:47:15'),

(10570, 7031, 4, 90.00, 6095, NULL, NULL, '2026-04-10 13:48:16'),

(10571, 7016, 4, 33.00, 6095, NULL, NULL, '2026-04-10 11:46:17'),

(10572, 7035, 2, 185.00, 6095, NULL, NULL, '2026-04-10 18:58:18'),

(10573, 7007, 5, 55.00, 6095, NULL, NULL, '2026-04-10 10:09:19'),

(10574, 7013, 1, 3200.00, 6095, NULL, NULL, '2026-04-10 18:37:20'),

(10575, 7033, 3, 270.00, 6095, NULL, NULL, '2026-04-10 16:24:21'),

(10576, 7023, 3, 470.00, 6095, NULL, NULL, '2026-04-10 16:11:22'),

(10577, 7029, 5, 12000.00, 6095, 9007, NULL, '2026-04-10 18:17:23'),

(10578, 7021, 1, 52.00, 6095, 9006, NULL, '2026-04-10 12:19:24'),

(10579, 7026, 4, 8200.00, 6095, 9007, NULL, '2026-04-10 14:03:25'),

(10580, 7031, 5, 90.00, 6095, NULL, NULL, '2026-04-10 17:57:26'),

(10581, 7030, 5, 125.00, 6095, NULL, NULL, '2026-04-10 18:32:27'),

(10582, 7023, 4, 470.00, 6095, NULL, NULL, '2026-04-10 13:20:28'),

(10583, 7029, 4, 12000.00, 6095, 9007, NULL, '2026-04-10 14:48:29'),

(10584, 7035, 2, 185.00, 6095, NULL, NULL, '2026-04-10 11:02:30'),

(10585, 7020, 2, 105.00, 6095, 9005, NULL, '2026-04-10 15:33:31'),

(10586, 7017, 3, 115.00, 6095, NULL, NULL, '2026-04-10 18:56:32'),

(10587, 7021, 5, 52.00, 6095, 9006, NULL, '2026-04-10 14:06:33'),

(10588, 7013, 3, 3200.00, 6095, NULL, NULL, '2026-04-10 13:10:34'),

(10589, 7034, 1, 45.00, 6095, NULL, NULL, '2026-04-10 13:17:35'),

(10590, 7020, 1, 105.00, 6096, 9005, NULL, '2026-04-11 12:08:00'),

(10591, 7007, 5, 55.00, 6096, NULL, NULL, '2026-04-11 15:55:01'),

(10592, 7017, 2, 115.00, 6096, NULL, NULL, '2026-04-11 12:16:02'),

(10593, 7025, 4, 175.00, 6096, NULL, NULL, '2026-04-11 11:31:03'),

(10594, 7016, 2, 33.00, 6096, NULL, NULL, '2026-04-11 16:18:04'),

(10595, 7026, 2, 8200.00, 6096, 9007, NULL, '2026-04-11 12:40:05'),

(10596, 7029, 1, 12000.00, 6096, 9007, NULL, '2026-04-11 17:54:06'),

(10597, 7002, 2, 35.00, 6096, 9013, NULL, '2026-04-11 09:27:07'),

(10598, 7006, 1, 110.00, 6096, 9002, NULL, '2026-04-11 16:35:08'),

(10599, 7034, 5, 45.00, 6096, NULL, NULL, '2026-04-11 12:45:09'),

(10600, 7028, 2, 52000.00, 6096, 9009, NULL, '2026-04-11 09:26:10'),

(10601, 7003, 3, 120.00, 6096, NULL, NULL, '2026-04-11 18:24:11'),

(10602, 7011, 5, 180.00, 6096, NULL, NULL, '2026-04-11 12:40:12'),

(10603, 7013, 3, 3200.00, 6096, NULL, NULL, '2026-04-11 16:33:13'),

(10604, 7003, 2, 120.00, 6096, NULL, NULL, '2026-04-11 13:53:14'),

(10605, 7026, 2, 8200.00, 6096, 9007, NULL, '2026-04-11 13:42:15'),

(10606, 7016, 4, 33.00, 6096, NULL, NULL, '2026-04-11 16:50:16'),

(10607, 7018, 4, 58.00, 6096, NULL, NULL, '2026-04-11 18:22:17'),

(10608, 7032, 5, 58.00, 6096, NULL, NULL, '2026-04-11 16:18:18'),

(10609, 7021, 1, 52.00, 6096, 9006, NULL, '2026-04-11 12:07:19'),

(10610, 7000, 3, 40.00, 6096, 9013, NULL, '2026-04-11 15:28:20'),

(10611, 7012, 3, 8500.00, 6096, NULL, NULL, '2026-04-11 12:42:21'),

(10612, 7005, 4, 85.00, 6096, 9002, NULL, '2026-04-11 10:11:22'),

(10613, 7029, 4, 12000.00, 6096, 9007, NULL, '2026-04-11 14:42:23'),

(10614, 7028, 1, 52000.00, 6096, 9009, NULL, '2026-04-11 14:44:24'),

(10615, 7026, 4, 8200.00, 6096, 9007, NULL, '2026-04-11 11:49:25'),

(10616, 7030, 4, 125.00, 6096, NULL, NULL, '2026-04-11 16:38:26'),

(10617, 7032, 4, 58.00, 6096, NULL, NULL, '2026-04-11 12:01:27'),

(10618, 7027, 3, 3100.00, 6096, 9008, NULL, '2026-04-11 13:32:28'),

(10619, 7028, 2, 52000.00, 6096, 9009, NULL, '2026-04-11 15:03:29'),

(10620, 7032, 5, 58.00, 6096, NULL, NULL, '2026-04-11 14:16:30'),

(10621, 7004, 1, 60.00, 6097, NULL, NULL, '2026-04-12 09:47:00'),

(10622, 7031, 5, 90.00, 6097, NULL, NULL, '2026-04-12 18:58:01'),

(10623, 7005, 2, 85.00, 6097, 9002, NULL, '2026-04-12 10:47:02'),

(10624, 7014, 5, 42.00, 6097, NULL, NULL, '2026-04-12 15:12:03'),

(10625, 7031, 5, 90.00, 6097, NULL, NULL, '2026-04-12 13:50:04'),

(10626, 7021, 3, 52.00, 6097, 9006, NULL, '2026-04-12 15:32:05'),

(10627, 7003, 1, 120.00, 6097, NULL, NULL, '2026-04-12 13:17:06'),

(10628, 7008, 4, 250.00, 6097, NULL, NULL, '2026-04-12 12:06:07'),

(10629, 7000, 3, 40.00, 6097, 9013, NULL, '2026-04-12 18:30:08'),

(10630, 7020, 4, 105.00, 6097, 9005, NULL, '2026-04-12 13:27:09'),

(10631, 7000, 1, 40.00, 6097, 9013, NULL, '2026-04-12 12:26:10'),

(10632, 7013, 5, 3200.00, 6097, NULL, NULL, '2026-04-12 13:30:11'),

(10633, 7026, 3, 8200.00, 6097, 9007, NULL, '2026-04-12 17:32:12'),

(10634, 7005, 2, 85.00, 6097, 9002, NULL, '2026-04-12 15:01:13'),

(10635, 7034, 4, 45.00, 6097, NULL, NULL, '2026-04-12 15:23:14'),

(10636, 7032, 5, 58.00, 6097, NULL, NULL, '2026-04-12 10:28:15'),

(10637, 7010, 2, 420.00, 6097, 9003, NULL, '2026-04-12 18:01:16'),

(10638, 7035, 4, 185.00, 6097, NULL, NULL, '2026-04-12 12:28:17'),

(10639, 7014, 3, 42.00, 6097, NULL, NULL, '2026-04-12 16:36:18'),

(10640, 7028, 1, 52000.00, 6097, 9009, NULL, '2026-04-12 13:21:19'),

(10641, 7021, 2, 52.00, 6097, 9006, NULL, '2026-04-12 10:06:20'),

(10642, 7015, 5, 28.00, 6097, NULL, NULL, '2026-04-12 11:13:21'),

(10643, 7013, 4, 3200.00, 6097, NULL, NULL, '2026-04-12 18:15:22'),

(10644, 7001, 1, 30.00, 6097, 9013, NULL, '2026-04-12 11:25:23'),

(10645, 7014, 5, 42.00, 6097, NULL, NULL, '2026-04-12 16:33:24'),

(10646, 7019, 5, 88.00, 6097, 9011, NULL, '2026-04-12 12:03:25'),

(10647, 7018, 4, 58.00, 6097, NULL, NULL, '2026-04-12 13:26:26'),

(10648, 7004, 3, 60.00, 6097, NULL, NULL, '2026-04-12 14:53:27'),

(10649, 7030, 2, 125.00, 6097, NULL, NULL, '2026-04-12 09:20:28'),

(10650, 7018, 5, 58.00, 6097, NULL, NULL, '2026-04-12 18:26:29'),

(10651, 7005, 1, 85.00, 6097, 9002, NULL, '2026-04-12 13:44:30'),

(10652, 7010, 2, 420.00, 6097, 9003, NULL, '2026-04-12 17:50:31'),

(10653, 7007, 4, 55.00, 6097, NULL, NULL, '2026-04-12 17:31:32'),

(10654, 7029, 3, 12000.00, 6097, 9007, NULL, '2026-04-12 12:20:33'),

(10655, 7011, 4, 180.00, 6097, NULL, NULL, '2026-04-12 16:32:34'),

(10656, 7035, 1, 185.00, 6098, NULL, NULL, '2026-04-13 18:29:00'),

(10657, 7033, 5, 270.00, 6098, NULL, NULL, '2026-04-13 11:04:01'),

(10658, 7034, 3, 45.00, 6098, NULL, NULL, '2026-04-13 17:56:02'),

(10659, 7019, 2, 88.00, 6098, 9011, NULL, '2026-04-13 14:40:03'),

(10660, 7028, 1, 52000.00, 6098, 9009, NULL, '2026-04-13 12:17:04'),

(10661, 7025, 3, 175.00, 6098, NULL, NULL, '2026-04-13 15:37:05'),

(10662, 7033, 3, 270.00, 6098, NULL, NULL, '2026-04-13 14:39:06'),

(10663, 7013, 4, 3200.00, 6098, NULL, NULL, '2026-04-13 13:35:07'),

(10664, 7000, 5, 40.00, 6098, 9013, NULL, '2026-04-13 12:04:08'),

(10665, 7012, 5, 8500.00, 6098, NULL, NULL, '2026-04-13 11:06:09'),

(10666, 7007, 2, 55.00, 6098, NULL, NULL, '2026-04-13 13:11:10'),

(10667, 7001, 3, 30.00, 6098, 9013, NULL, '2026-04-13 18:06:11'),

(10668, 7028, 2, 52000.00, 6098, 9009, NULL, '2026-04-13 17:37:12'),

(10669, 7018, 4, 58.00, 6098, NULL, NULL, '2026-04-13 14:36:13'),

(10670, 7001, 5, 30.00, 6098, 9013, NULL, '2026-04-13 18:17:14'),

(10671, 7002, 5, 35.00, 6098, 9013, NULL, '2026-04-13 16:13:15'),

(10672, 7013, 2, 3200.00, 6098, NULL, NULL, '2026-04-13 09:50:16'),

(10673, 7010, 2, 420.00, 6098, 9003, NULL, '2026-04-13 12:05:17'),

(10674, 7008, 5, 250.00, 6098, NULL, NULL, '2026-04-13 11:09:18'),

(10675, 7031, 2, 90.00, 6098, NULL, NULL, '2026-04-13 16:55:19'),

(10676, 7001, 1, 30.00, 6098, 9013, NULL, '2026-04-13 14:04:20'),

(10677, 7019, 1, 88.00, 6098, 9011, NULL, '2026-04-13 11:32:21'),

(10678, 7019, 4, 88.00, 6098, 9011, NULL, '2026-04-13 15:42:22'),

(10679, 7002, 4, 35.00, 6098, 9013, NULL, '2026-04-13 14:19:23'),

(10680, 7028, 5, 52000.00, 6098, 9009, NULL, '2026-04-13 10:15:24'),

(10681, 7015, 5, 28.00, 6098, NULL, NULL, '2026-04-13 15:24:25'),

(10682, 7001, 4, 30.00, 6098, 9013, NULL, '2026-04-13 16:22:26'),

(10683, 7030, 3, 125.00, 6098, NULL, NULL, '2026-04-13 17:20:27'),

(10684, 7003, 5, 120.00, 6098, NULL, NULL, '2026-04-13 10:56:28'),

(10685, 7021, 5, 52.00, 6098, 9006, NULL, '2026-04-13 12:10:29'),

(10686, 7034, 3, 45.00, 6099, NULL, NULL, '2026-04-14 14:57:00'),

(10687, 7010, 2, 420.00, 6099, 9003, NULL, '2026-04-14 18:46:01'),

(10688, 7009, 3, 480.00, 6099, 9003, NULL, '2026-04-14 17:00:02'),

(10689, 7022, 4, 260.00, 6099, 9006, NULL, '2026-04-14 15:53:03'),

(10690, 7023, 1, 470.00, 6099, NULL, NULL, '2026-04-14 10:12:04'),

(10691, 7015, 5, 28.00, 6099, NULL, NULL, '2026-04-14 11:46:05'),

(10692, 7029, 3, 12000.00, 6099, 9007, NULL, '2026-04-14 10:11:06'),

(10693, 7005, 4, 85.00, 6099, 9002, NULL, '2026-04-14 09:17:07'),

(10694, 7014, 5, 42.00, 6099, NULL, NULL, '2026-04-14 12:44:08'),

(10695, 7018, 5, 58.00, 6099, NULL, NULL, '2026-04-14 15:11:09'),

(10696, 7000, 1, 40.00, 6099, 9013, NULL, '2026-04-14 13:17:10'),

(10697, 7012, 5, 8500.00, 6099, NULL, NULL, '2026-04-14 14:07:11'),

(10698, 7003, 3, 120.00, 6099, NULL, NULL, '2026-04-14 16:36:12'),

(10699, 7020, 1, 105.00, 6099, 9005, NULL, '2026-04-14 18:59:13'),

(10700, 7009, 4, 480.00, 6099, 9003, NULL, '2026-04-14 10:07:14'),

(10701, 7026, 1, 8200.00, 6099, 9007, NULL, '2026-04-14 11:46:15'),

(10702, 7030, 1, 125.00, 6099, NULL, NULL, '2026-04-14 11:20:16'),

(10703, 7017, 5, 115.00, 6099, NULL, NULL, '2026-04-14 09:49:17'),

(10704, 7020, 2, 105.00, 6099, 9005, NULL, '2026-04-14 09:13:18'),

(10705, 7003, 3, 120.00, 6099, NULL, NULL, '2026-04-14 16:05:19'),

(10706, 7020, 2, 105.00, 6099, 9005, NULL, '2026-04-14 13:53:20'),

(10707, 7022, 2, 260.00, 6099, 9006, NULL, '2026-04-14 11:19:21'),

(10708, 7025, 1, 175.00, 6099, NULL, NULL, '2026-04-14 15:45:22'),

(10709, 7012, 3, 8500.00, 6099, NULL, NULL, '2026-04-14 11:17:23'),

(10710, 7008, 2, 250.00, 6099, NULL, NULL, '2026-04-14 18:20:24'),

(10711, 7004, 4, 60.00, 6099, NULL, NULL, '2026-04-14 12:53:25'),

(10712, 7016, 2, 33.00, 6099, NULL, NULL, '2026-04-14 13:56:26'),

(10713, 7013, 2, 3200.00, 6099, NULL, NULL, '2026-04-14 11:18:27'),

(10714, 7003, 3, 120.00, 6099, NULL, NULL, '2026-04-14 16:16:28'),

(10715, 7010, 1, 420.00, 6099, 9003, NULL, '2026-04-14 16:22:29'),

(10716, 7034, 5, 45.00, 6099, NULL, NULL, '2026-04-14 14:22:30'),

(10717, 7003, 5, 120.00, 6099, NULL, NULL, '2026-04-14 16:53:31'),

(10718, 7012, 2, 8500.00, 6099, NULL, NULL, '2026-04-14 09:53:32'),

(10719, 7019, 5, 88.00, 6099, 9011, NULL, '2026-04-14 15:09:33'),

(10720, 7022, 5, 260.00, 6099, 9006, NULL, '2026-04-14 18:13:34'),

(10721, 7024, 2, 415.00, 6100, NULL, NULL, '2026-04-15 14:50:00'),

(10722, 7024, 1, 415.00, 6100, NULL, NULL, '2026-04-15 10:19:01'),

(10723, 7033, 2, 270.00, 6100, NULL, NULL, '2026-04-15 14:29:02'),

(10724, 7001, 4, 30.00, 6100, 9013, NULL, '2026-04-15 11:29:03'),

(10725, 7014, 1, 42.00, 6100, NULL, NULL, '2026-04-15 11:12:04'),

(10726, 7023, 2, 470.00, 6100, NULL, NULL, '2026-04-15 13:19:05'),

(10727, 7014, 1, 42.00, 6100, NULL, NULL, '2026-04-15 11:15:06'),

(10728, 7019, 2, 88.00, 6100, 9011, NULL, '2026-04-15 15:05:07'),

(10729, 7005, 2, 85.00, 6100, 9002, NULL, '2026-04-15 11:43:08'),

(10730, 7002, 5, 35.00, 6100, 9013, NULL, '2026-04-15 14:00:09'),

(10731, 7003, 4, 120.00, 6100, NULL, NULL, '2026-04-15 11:22:10'),

(10732, 7026, 1, 8200.00, 6100, 9007, NULL, '2026-04-15 16:35:11'),

(10733, 7003, 4, 120.00, 6100, NULL, NULL, '2026-04-15 12:58:12'),

(10734, 7020, 4, 105.00, 6100, 9005, NULL, '2026-04-15 15:53:13'),

(10735, 7026, 4, 8200.00, 6100, 9007, NULL, '2026-04-15 12:48:14'),

(10736, 7027, 1, 3100.00, 6100, 9008, NULL, '2026-04-15 15:08:15'),

(10737, 7003, 3, 120.00, 6100, NULL, NULL, '2026-04-15 11:25:16'),

(10738, 7022, 3, 260.00, 6100, 9006, NULL, '2026-04-15 13:52:17'),

(10739, 7000, 4, 40.00, 6100, 9013, NULL, '2026-04-15 18:25:18'),

(10740, 7031, 5, 90.00, 6100, NULL, NULL, '2026-04-15 10:22:19'),

(10741, 7013, 4, 3200.00, 6100, NULL, NULL, '2026-04-15 18:01:20'),

(10742, 7001, 2, 30.00, 6100, 9013, NULL, '2026-04-15 18:11:21'),

(10743, 7025, 2, 175.00, 6100, NULL, NULL, '2026-04-15 14:23:22'),

(10744, 7021, 3, 52.00, 6100, 9006, NULL, '2026-04-15 17:52:23'),

(10745, 7008, 1, 250.00, 6100, NULL, NULL, '2026-04-15 18:38:24'),

(10746, 7019, 4, 88.00, 6100, 9011, NULL, '2026-04-15 10:41:25'),

(10747, 7005, 2, 85.00, 6100, 9002, NULL, '2026-04-15 11:31:26'),

(10748, 7007, 2, 55.00, 6100, NULL, NULL, '2026-04-15 09:13:27'),

(10749, 7014, 3, 42.00, 6100, NULL, NULL, '2026-04-15 15:05:28'),

(10750, 7002, 3, 35.00, 6100, 9013, NULL, '2026-04-15 15:41:29'),

(10751, 7015, 2, 28.00, 6100, NULL, NULL, '2026-04-15 15:09:30'),

(10752, 7034, 3, 45.00, 6100, NULL, NULL, '2026-04-15 13:24:31'),

(10753, 7016, 4, 33.00, 6100, NULL, NULL, '2026-04-15 09:16:32'),

(10754, 7027, 3, 3100.00, 6101, 9008, NULL, '2026-04-16 13:40:00'),

(10755, 7014, 1, 42.00, 6101, NULL, NULL, '2026-04-16 18:07:01'),

(10756, 7016, 3, 33.00, 6101, NULL, NULL, '2026-04-16 09:34:02'),

(10757, 7023, 4, 470.00, 6101, NULL, NULL, '2026-04-16 12:11:03'),

(10758, 7015, 1, 28.00, 6101, NULL, NULL, '2026-04-16 17:06:04'),

(10759, 7010, 2, 420.00, 6101, 9003, NULL, '2026-04-16 11:40:05'),

(10760, 7018, 4, 58.00, 6101, NULL, NULL, '2026-04-16 15:57:06'),

(10761, 7031, 3, 90.00, 6101, NULL, NULL, '2026-04-16 14:29:07'),

(10762, 7000, 5, 40.00, 6101, 9013, NULL, '2026-04-16 12:58:08'),

(10763, 7022, 5, 260.00, 6101, 9006, NULL, '2026-04-16 18:29:09'),

(10764, 7012, 1, 8500.00, 6101, NULL, NULL, '2026-04-16 10:20:10'),

(10765, 7020, 3, 105.00, 6101, 9005, NULL, '2026-04-16 09:09:11'),

(10766, 7001, 5, 30.00, 6101, 9013, NULL, '2026-04-16 10:24:12'),

(10767, 7027, 5, 3100.00, 6101, 9008, NULL, '2026-04-16 10:21:13'),

(10768, 7022, 3, 260.00, 6101, 9006, NULL, '2026-04-16 15:25:14'),

(10769, 7013, 1, 3200.00, 6101, NULL, NULL, '2026-04-16 11:47:15'),

(10770, 7008, 3, 250.00, 6101, NULL, NULL, '2026-04-16 10:53:16'),

(10771, 7009, 4, 480.00, 6101, 9003, NULL, '2026-04-16 10:50:17'),

(10772, 7014, 2, 42.00, 6101, NULL, NULL, '2026-04-16 18:16:18'),

(10773, 7015, 3, 28.00, 6101, NULL, NULL, '2026-04-16 18:32:19'),

(10774, 7001, 5, 30.00, 6101, 9013, NULL, '2026-04-16 12:44:20'),

(10775, 7016, 1, 33.00, 6101, NULL, NULL, '2026-04-16 14:36:21'),

(10776, 7006, 4, 110.00, 6101, 9002, NULL, '2026-04-16 12:48:22'),

(10777, 7035, 4, 185.00, 6101, NULL, NULL, '2026-04-16 13:47:23'),

(10778, 7027, 2, 3100.00, 6101, 9008, NULL, '2026-04-16 13:32:24'),

(10779, 7019, 1, 88.00, 6101, 9011, NULL, '2026-04-16 18:25:25'),

(10780, 7029, 2, 12000.00, 6101, 9007, NULL, '2026-04-16 13:17:26'),

(10781, 7014, 1, 42.00, 6101, NULL, NULL, '2026-04-16 15:13:27'),

(10782, 7024, 1, 415.00, 6101, NULL, NULL, '2026-04-16 15:42:28'),

(10783, 7018, 2, 58.00, 6101, NULL, NULL, '2026-04-16 13:17:29'),

(10784, 7025, 4, 175.00, 6101, NULL, NULL, '2026-04-16 18:50:30'),

(10785, 7010, 3, 420.00, 6101, 9003, NULL, '2026-04-16 10:14:31'),

(10786, 7031, 2, 90.00, 6101, NULL, NULL, '2026-04-16 09:45:32'),

(10787, 7031, 3, 90.00, 6101, NULL, NULL, '2026-04-16 12:04:33'),

(10788, 7010, 4, 420.00, 6102, 9003, NULL, '2026-04-17 16:18:00'),

(10789, 7009, 4, 480.00, 6102, 9003, NULL, '2026-04-17 11:59:01'),

(10790, 7027, 2, 3100.00, 6102, 9008, NULL, '2026-04-17 15:18:02'),

(10791, 7003, 1, 120.00, 6102, NULL, NULL, '2026-04-17 17:53:03'),

(10792, 7021, 3, 52.00, 6102, 9006, NULL, '2026-04-17 16:41:04'),

(10793, 7022, 2, 260.00, 6102, 9006, NULL, '2026-04-17 10:24:05'),

(10794, 7003, 5, 120.00, 6102, NULL, NULL, '2026-04-17 15:26:06'),

(10795, 7020, 4, 105.00, 6102, 9005, NULL, '2026-04-17 12:40:07'),

(10796, 7035, 1, 185.00, 6102, NULL, NULL, '2026-04-17 18:14:08'),

(10797, 7014, 2, 42.00, 6102, NULL, NULL, '2026-04-17 18:39:09'),

(10798, 7009, 5, 480.00, 6102, 9003, NULL, '2026-04-17 10:38:10'),

(10799, 7018, 5, 58.00, 6102, NULL, NULL, '2026-04-17 15:01:11'),

(10800, 7035, 3, 185.00, 6102, NULL, NULL, '2026-04-17 18:15:12'),

(10801, 7011, 2, 180.00, 6102, NULL, NULL, '2026-04-17 18:40:13'),

(10802, 7032, 4, 58.00, 6102, NULL, NULL, '2026-04-17 10:23:14'),

(10803, 7026, 1, 8200.00, 6102, 9007, NULL, '2026-04-17 18:56:15'),

(10804, 7022, 4, 260.00, 6102, 9006, NULL, '2026-04-17 17:32:16'),

(10805, 7013, 2, 3200.00, 6102, NULL, NULL, '2026-04-17 11:29:17'),

(10806, 7024, 3, 415.00, 6102, NULL, NULL, '2026-04-17 12:11:18'),

(10807, 7028, 4, 52000.00, 6102, 9009, NULL, '2026-04-17 12:20:19'),

(10808, 7010, 2, 420.00, 6102, 9003, NULL, '2026-04-17 13:04:20'),

(10809, 7035, 1, 185.00, 6102, NULL, NULL, '2026-04-17 12:36:21'),

(10810, 7013, 4, 3200.00, 6102, NULL, NULL, '2026-04-17 16:15:22'),

(10811, 7016, 5, 33.00, 6102, NULL, NULL, '2026-04-17 16:15:23'),

(10812, 7000, 2, 40.00, 6102, 9013, NULL, '2026-04-17 16:32:24'),

(10813, 7008, 1, 250.00, 6102, NULL, NULL, '2026-04-17 18:53:25'),

(10814, 7003, 3, 120.00, 6102, NULL, NULL, '2026-04-17 11:15:26'),

(10815, 7006, 4, 110.00, 6102, 9002, NULL, '2026-04-17 10:00:27'),

(10816, 7025, 1, 175.00, 6102, NULL, NULL, '2026-04-17 15:55:28'),

(10817, 7024, 5, 415.00, 6102, NULL, NULL, '2026-04-17 16:55:29'),

(10818, 7005, 4, 85.00, 6102, 9002, NULL, '2026-04-17 10:50:30'),

(10819, 7009, 4, 480.00, 6102, 9003, NULL, '2026-04-17 13:56:31'),

(10820, 7014, 5, 42.00, 6102, NULL, NULL, '2026-04-17 10:45:32'),

(10821, 7012, 5, 8500.00, 6102, NULL, NULL, '2026-04-17 17:45:33'),

(10822, 7014, 1, 42.00, 6102, NULL, NULL, '2026-04-17 16:30:34'),

(10823, 7035, 1, 185.00, 6102, NULL, NULL, '2026-04-17 13:51:35'),

(10824, 7023, 4, 470.00, 6103, NULL, NULL, '2026-04-18 18:57:00'),

(10825, 7019, 2, 88.00, 6103, 9011, NULL, '2026-04-18 14:41:01'),

(10826, 7028, 2, 52000.00, 6103, 9009, NULL, '2026-04-18 18:54:02'),

(10827, 7005, 5, 85.00, 6103, 9002, NULL, '2026-04-18 14:33:03'),

(10828, 7027, 3, 3100.00, 6103, 9008, NULL, '2026-04-18 15:55:04'),

(10829, 7010, 4, 420.00, 6103, 9003, NULL, '2026-04-18 11:55:05'),

(10830, 7026, 5, 8200.00, 6103, 9007, NULL, '2026-04-18 16:11:06'),

(10831, 7021, 4, 52.00, 6103, 9006, NULL, '2026-04-18 15:00:07'),

(10832, 7014, 1, 42.00, 6103, NULL, NULL, '2026-04-18 14:14:08'),

(10833, 7007, 3, 55.00, 6103, NULL, NULL, '2026-04-18 12:14:09'),

(10834, 7016, 2, 33.00, 6103, NULL, NULL, '2026-04-18 13:38:10'),

(10835, 7022, 1, 260.00, 6103, 9006, NULL, '2026-04-18 12:22:11'),

(10836, 7010, 4, 420.00, 6103, 9003, NULL, '2026-04-18 16:36:12'),

(10837, 7002, 1, 35.00, 6103, 9013, NULL, '2026-04-18 17:57:13'),

(10838, 7024, 2, 415.00, 6103, NULL, NULL, '2026-04-18 12:23:14'),

(10839, 7009, 1, 480.00, 6103, 9003, NULL, '2026-04-18 15:40:15'),

(10840, 7025, 1, 175.00, 6103, NULL, NULL, '2026-04-18 14:32:16'),

(10841, 7018, 1, 58.00, 6103, NULL, NULL, '2026-04-18 13:35:17'),

(10842, 7013, 5, 3200.00, 6103, NULL, NULL, '2026-04-18 17:55:18'),

(10843, 7001, 1, 30.00, 6103, 9013, NULL, '2026-04-18 09:28:19'),

(10844, 7031, 5, 90.00, 6103, NULL, NULL, '2026-04-18 17:15:20'),

(10845, 7012, 2, 8500.00, 6103, NULL, NULL, '2026-04-18 13:51:21'),

(10846, 7026, 2, 8200.00, 6103, 9007, NULL, '2026-04-18 12:14:22'),

(10847, 7030, 4, 125.00, 6103, NULL, NULL, '2026-04-18 11:02:23'),

(10848, 7011, 5, 180.00, 6103, NULL, NULL, '2026-04-18 13:35:24'),

(10849, 7001, 3, 30.00, 6103, 9013, NULL, '2026-04-18 10:47:25'),

(10850, 7017, 2, 115.00, 6103, NULL, NULL, '2026-04-18 10:57:26'),

(10851, 7011, 2, 180.00, 6103, NULL, NULL, '2026-04-18 17:19:27'),

(10852, 7002, 1, 35.00, 6103, 9013, NULL, '2026-04-18 12:14:28'),

(10853, 7012, 2, 8500.00, 6103, NULL, NULL, '2026-04-18 18:48:29'),

(10854, 7008, 5, 250.00, 6103, NULL, NULL, '2026-04-18 16:29:30'),

(10855, 7033, 1, 270.00, 6103, NULL, NULL, '2026-04-18 17:56:31'),

(10856, 7004, 1, 60.00, 6103, NULL, NULL, '2026-04-18 14:50:32'),

(10857, 7013, 1, 3200.00, 6103, NULL, NULL, '2026-04-18 12:30:33'),

(10858, 7021, 3, 52.00, 6104, 9006, NULL, '2026-04-19 17:30:00'),

(10859, 7028, 5, 52000.00, 6104, 9009, NULL, '2026-04-19 15:49:01'),

(10860, 7002, 3, 35.00, 6104, 9013, NULL, '2026-04-19 12:59:02'),

(10861, 7013, 3, 3200.00, 6104, NULL, NULL, '2026-04-19 16:59:03'),

(10862, 7010, 3, 420.00, 6104, 9003, NULL, '2026-04-19 14:09:04'),

(10863, 7017, 3, 115.00, 6104, NULL, NULL, '2026-04-19 14:46:05'),

(10864, 7000, 3, 40.00, 6104, 9013, NULL, '2026-04-19 14:28:06'),

(10865, 7012, 3, 8500.00, 6104, NULL, NULL, '2026-04-19 15:36:07'),

(10866, 7005, 4, 85.00, 6104, 9002, NULL, '2026-04-19 15:00:08'),

(10867, 7027, 4, 3100.00, 6104, 9008, NULL, '2026-04-19 09:26:09'),

(10868, 7033, 3, 270.00, 6104, NULL, NULL, '2026-04-19 11:29:10'),

(10869, 7008, 3, 250.00, 6104, NULL, NULL, '2026-04-19 09:52:11'),

(10870, 7008, 2, 250.00, 6104, NULL, NULL, '2026-04-19 12:42:12'),

(10871, 7016, 3, 33.00, 6104, NULL, NULL, '2026-04-19 13:53:13'),

(10872, 7020, 3, 105.00, 6104, 9005, NULL, '2026-04-19 09:20:14'),

(10873, 7030, 4, 125.00, 6104, NULL, NULL, '2026-04-19 15:20:15'),

(10874, 7035, 5, 185.00, 6104, NULL, NULL, '2026-04-19 17:47:16'),

(10875, 7034, 2, 45.00, 6104, NULL, NULL, '2026-04-19 12:39:17'),

(10876, 7035, 5, 185.00, 6104, NULL, NULL, '2026-04-19 16:54:18'),

(10877, 7023, 3, 470.00, 6104, NULL, NULL, '2026-04-19 10:04:19'),

(10878, 7026, 2, 8200.00, 6104, 9007, NULL, '2026-04-19 11:20:20'),

(10879, 7012, 4, 8500.00, 6104, NULL, NULL, '2026-04-19 18:30:21'),

(10880, 7001, 1, 30.00, 6104, 9013, NULL, '2026-04-19 15:44:22'),

(10881, 7019, 4, 88.00, 6104, 9011, NULL, '2026-04-19 12:17:23'),

(10882, 7013, 5, 3200.00, 6104, NULL, NULL, '2026-04-19 18:24:24'),

(10883, 7020, 1, 105.00, 6104, 9005, NULL, '2026-04-19 10:03:25'),

(10884, 7018, 3, 58.00, 6104, NULL, NULL, '2026-04-19 13:34:26'),

(10885, 7017, 3, 115.00, 6104, NULL, NULL, '2026-04-19 16:59:27'),

(10886, 7034, 3, 45.00, 6104, NULL, NULL, '2026-04-19 10:30:28'),

(10887, 7017, 2, 115.00, 6104, NULL, NULL, '2026-04-19 10:20:29'),

(10888, 7002, 4, 35.00, 6104, 9013, NULL, '2026-04-19 11:55:30'),

(10889, 7016, 2, 33.00, 6104, NULL, NULL, '2026-04-19 18:19:31'),

(10890, 7027, 5, 3100.00, 6104, 9008, NULL, '2026-04-19 12:35:32'),

(10891, 7017, 1, 115.00, 6104, NULL, NULL, '2026-04-19 16:15:33'),

(10892, 7013, 3, 3200.00, 6104, NULL, NULL, '2026-04-19 18:34:34'),

(10893, 7020, 3, 105.00, 6104, 9005, NULL, '2026-04-19 17:33:35'),

(10894, 7005, 5, 85.00, 6105, 9002, NULL, '2026-04-20 14:29:00'),

(10895, 7007, 5, 55.00, 6105, NULL, NULL, '2026-04-20 15:56:01'),

(10896, 7028, 1, 52000.00, 6105, 9009, NULL, '2026-04-20 15:36:02'),

(10897, 7033, 3, 270.00, 6105, NULL, NULL, '2026-04-20 09:39:03'),

(10898, 7029, 4, 12000.00, 6105, 9007, NULL, '2026-04-20 09:00:04'),

(10899, 7006, 2, 110.00, 6105, 9002, NULL, '2026-04-20 14:27:05'),

(10900, 7002, 2, 35.00, 6105, 9013, NULL, '2026-04-20 13:54:06'),

(10901, 7009, 2, 480.00, 6105, 9003, NULL, '2026-04-20 18:43:07'),

(10902, 7026, 3, 8200.00, 6105, 9007, NULL, '2026-04-20 17:29:08'),

(10903, 7022, 2, 260.00, 6105, 9006, NULL, '2026-04-20 18:59:09'),

(10904, 7032, 3, 58.00, 6105, NULL, NULL, '2026-04-20 18:09:10'),

(10905, 7018, 2, 58.00, 6105, NULL, NULL, '2026-04-20 11:13:11'),

(10906, 7021, 3, 52.00, 6105, 9006, NULL, '2026-04-20 11:06:12'),

(10907, 7005, 1, 85.00, 6105, 9002, NULL, '2026-04-20 17:38:13'),

(10908, 7035, 1, 185.00, 6105, NULL, NULL, '2026-04-20 11:34:14'),

(10909, 7014, 3, 42.00, 6105, NULL, NULL, '2026-04-20 10:20:15'),

(10910, 7026, 3, 8200.00, 6105, 9007, NULL, '2026-04-20 12:42:16'),

(10911, 7031, 2, 90.00, 6105, NULL, NULL, '2026-04-20 12:19:17'),

(10912, 7029, 2, 12000.00, 6105, 9007, NULL, '2026-04-20 15:17:18'),

(10913, 7013, 2, 3200.00, 6105, NULL, NULL, '2026-04-20 12:49:19'),

(10914, 7004, 3, 60.00, 6105, NULL, NULL, '2026-04-20 09:08:20'),

(10915, 7035, 4, 185.00, 6105, NULL, NULL, '2026-04-20 10:53:21'),

(10916, 7035, 4, 185.00, 6105, NULL, NULL, '2026-04-20 09:28:22'),

(10917, 7026, 2, 8200.00, 6105, 9007, NULL, '2026-04-20 15:03:23'),

(10918, 7031, 4, 90.00, 6105, NULL, NULL, '2026-04-20 16:25:24'),

(10919, 7009, 2, 480.00, 6105, 9003, NULL, '2026-04-20 12:49:25'),

(10920, 7015, 4, 28.00, 6105, NULL, NULL, '2026-04-20 18:52:26'),

(10921, 7005, 1, 85.00, 6105, 9002, NULL, '2026-04-20 10:11:27'),

(10922, 7034, 5, 45.00, 6105, NULL, NULL, '2026-04-20 18:46:28'),

(10923, 7024, 5, 415.00, 6105, NULL, NULL, '2026-04-20 10:10:29'),

(10924, 7010, 5, 420.00, 6106, 9003, NULL, '2026-04-21 15:48:00'),

(10925, 7016, 5, 33.00, 6106, NULL, NULL, '2026-04-21 17:10:01'),

(10926, 7019, 2, 88.00, 6106, 9011, NULL, '2026-04-21 10:00:02'),

(10927, 7029, 3, 12000.00, 6106, 9007, NULL, '2026-04-21 12:05:03'),

(10928, 7034, 4, 45.00, 6106, NULL, NULL, '2026-04-21 10:07:04'),

(10929, 7003, 4, 120.00, 6106, NULL, NULL, '2026-04-21 16:26:05'),

(10930, 7029, 5, 12000.00, 6106, 9007, NULL, '2026-04-21 16:08:06'),

(10931, 7009, 5, 480.00, 6106, 9003, NULL, '2026-04-21 09:19:07'),

(10932, 7032, 4, 58.00, 6106, NULL, NULL, '2026-04-21 16:57:08'),

(10933, 7011, 3, 180.00, 6106, NULL, NULL, '2026-04-21 11:20:09'),

(10934, 7008, 5, 250.00, 6106, NULL, NULL, '2026-04-21 14:39:10'),

(10935, 7033, 1, 270.00, 6106, NULL, NULL, '2026-04-21 16:31:11'),

(10936, 7017, 5, 115.00, 6106, NULL, NULL, '2026-04-21 12:08:12'),

(10937, 7025, 2, 175.00, 6106, NULL, NULL, '2026-04-21 17:08:13'),

(10938, 7003, 2, 120.00, 6106, NULL, NULL, '2026-04-21 12:42:14'),

(10939, 7029, 1, 12000.00, 6106, 9007, NULL, '2026-04-21 10:45:15'),

(10940, 7000, 4, 40.00, 6106, 9013, NULL, '2026-04-21 13:56:16'),

(10941, 7019, 5, 88.00, 6106, 9011, NULL, '2026-04-21 10:15:17'),

(10942, 7013, 2, 3200.00, 6106, NULL, NULL, '2026-04-21 13:11:18'),

(10943, 7009, 3, 480.00, 6106, 9003, NULL, '2026-04-21 14:45:19'),

(10944, 7035, 4, 185.00, 6106, NULL, NULL, '2026-04-21 18:33:20'),

(10945, 7005, 5, 85.00, 6106, 9002, NULL, '2026-04-21 18:56:21'),

(10946, 7010, 3, 420.00, 6106, 9003, NULL, '2026-04-21 11:20:22'),

(10947, 7003, 4, 120.00, 6106, NULL, NULL, '2026-04-21 14:42:23'),

(10948, 7024, 2, 415.00, 6106, NULL, NULL, '2026-04-21 18:47:24'),

(10949, 7007, 1, 55.00, 6106, NULL, NULL, '2026-04-21 15:40:25'),

(10950, 7001, 1, 30.00, 6106, 9013, NULL, '2026-04-21 12:11:26'),

(10951, 7004, 1, 60.00, 6106, NULL, NULL, '2026-04-21 11:40:27'),

(10952, 7032, 1, 58.00, 6106, NULL, NULL, '2026-04-21 12:10:28'),

(10953, 7019, 4, 88.00, 6106, 9011, NULL, '2026-04-21 14:00:29'),

(10954, 7003, 5, 120.00, 6106, NULL, NULL, '2026-04-21 16:30:30'),

(10955, 7009, 3, 480.00, 6106, 9003, NULL, '2026-04-21 12:40:31'),

(10956, 7030, 5, 125.00, 6106, NULL, NULL, '2026-04-21 15:28:32'),

(10957, 7033, 2, 270.00, 6106, NULL, NULL, '2026-04-21 16:39:33'),

(10958, 7024, 3, 415.00, 6106, NULL, NULL, '2026-04-21 17:28:34'),

(10959, 7001, 1, 30.00, 6106, 9013, NULL, '2026-04-21 13:41:35'),

(10960, 7016, 4, 33.00, 6107, NULL, NULL, '2026-04-22 13:24:00'),

(10961, 7011, 5, 180.00, 6107, NULL, NULL, '2026-04-22 15:57:01'),

(10962, 7010, 4, 420.00, 6107, 9003, NULL, '2026-04-22 16:20:02'),

(10963, 7001, 2, 30.00, 6107, 9013, NULL, '2026-04-22 13:00:03'),

(10964, 7000, 1, 40.00, 6107, 9013, NULL, '2026-04-22 13:45:04'),

(10965, 7032, 5, 58.00, 6107, NULL, NULL, '2026-04-22 13:13:05'),

(10966, 7035, 5, 185.00, 6107, NULL, NULL, '2026-04-22 18:04:06'),

(10967, 7004, 1, 60.00, 6107, NULL, NULL, '2026-04-22 15:08:07'),

(10968, 7020, 2, 105.00, 6107, 9005, NULL, '2026-04-22 16:52:08'),

(10969, 7009, 2, 480.00, 6107, 9003, NULL, '2026-04-22 12:25:09'),

(10970, 7005, 2, 85.00, 6107, 9002, NULL, '2026-04-22 15:25:10'),

(10971, 7021, 5, 52.00, 6107, 9006, NULL, '2026-04-22 12:15:11'),

(10972, 7017, 3, 115.00, 6107, NULL, NULL, '2026-04-22 10:14:12'),

(10973, 7019, 3, 88.00, 6107, 9011, NULL, '2026-04-22 11:57:13'),

(10974, 7007, 4, 55.00, 6107, NULL, NULL, '2026-04-22 10:46:14'),

(10975, 7022, 5, 260.00, 6107, 9006, NULL, '2026-04-22 11:13:15'),

(10976, 7019, 4, 88.00, 6107, 9011, NULL, '2026-04-22 11:43:16'),

(10977, 7034, 3, 45.00, 6107, NULL, NULL, '2026-04-22 14:00:17'),

(10978, 7013, 1, 3200.00, 6107, NULL, NULL, '2026-04-22 17:19:18'),

(10979, 7027, 5, 3100.00, 6107, 9008, NULL, '2026-04-22 10:49:19'),

(10980, 7035, 5, 185.00, 6107, NULL, NULL, '2026-04-22 16:14:20'),

(10981, 7015, 4, 28.00, 6107, NULL, NULL, '2026-04-22 13:52:21'),

(10982, 7033, 1, 270.00, 6107, NULL, NULL, '2026-04-22 17:47:22'),

(10983, 7021, 5, 52.00, 6107, 9006, NULL, '2026-04-22 16:09:23'),

(10984, 7013, 1, 3200.00, 6107, NULL, NULL, '2026-04-22 14:56:24'),

(10985, 7018, 3, 58.00, 6107, NULL, NULL, '2026-04-22 09:24:25'),

(10986, 7029, 3, 12000.00, 6107, 9007, NULL, '2026-04-22 10:40:26'),

(10987, 7011, 4, 180.00, 6107, NULL, NULL, '2026-04-22 15:37:27'),

(10988, 7033, 2, 270.00, 6107, NULL, NULL, '2026-04-22 16:48:28'),

(10989, 7009, 3, 480.00, 6107, 9003, NULL, '2026-04-22 12:33:29'),

(10990, 7005, 1, 85.00, 6107, 9002, NULL, '2026-04-22 10:46:30'),

(10991, 7027, 1, 3100.00, 6108, 9008, NULL, '2026-04-23 16:54:00'),

(10992, 7010, 3, 420.00, 6108, 9003, NULL, '2026-04-23 14:52:01'),

(10993, 7014, 3, 42.00, 6108, NULL, NULL, '2026-04-23 14:15:02'),

(10994, 7035, 3, 185.00, 6108, NULL, NULL, '2026-04-23 16:50:03'),

(10995, 7023, 1, 470.00, 6108, NULL, NULL, '2026-04-23 14:29:04'),

(10996, 7000, 3, 40.00, 6108, 9013, NULL, '2026-04-23 11:13:05'),

(10997, 7022, 5, 260.00, 6108, 9006, NULL, '2026-04-23 17:41:06'),

(10998, 7019, 3, 88.00, 6108, 9011, NULL, '2026-04-23 15:48:07'),

(10999, 7022, 3, 260.00, 6108, 9006, NULL, '2026-04-23 11:54:08'),

(11000, 7005, 4, 85.00, 6108, 9002, NULL, '2026-04-23 10:21:09'),

(11001, 7025, 3, 175.00, 6108, NULL, NULL, '2026-04-23 18:34:10'),

(11002, 7028, 2, 52000.00, 6108, 9009, NULL, '2026-04-23 14:53:11'),

(11003, 7017, 3, 115.00, 6108, NULL, NULL, '2026-04-23 10:58:12'),

(11004, 7033, 1, 270.00, 6108, NULL, NULL, '2026-04-23 15:20:13'),

(11005, 7007, 5, 55.00, 6108, NULL, NULL, '2026-04-23 16:40:14'),

(11006, 7011, 2, 180.00, 6108, NULL, NULL, '2026-04-23 15:12:15'),

(11007, 7003, 3, 120.00, 6108, NULL, NULL, '2026-04-23 16:22:16'),

(11008, 7023, 3, 470.00, 6108, NULL, NULL, '2026-04-23 16:57:17'),

(11009, 7005, 3, 85.00, 6108, 9002, NULL, '2026-04-23 11:10:18'),

(11010, 7018, 3, 58.00, 6108, NULL, NULL, '2026-04-23 09:07:19'),

(11011, 7027, 2, 3100.00, 6108, 9008, NULL, '2026-04-23 18:19:20'),

(11012, 7006, 5, 110.00, 6108, 9002, NULL, '2026-04-23 17:18:21'),

(11013, 7022, 5, 260.00, 6108, 9006, NULL, '2026-04-23 17:11:22'),

(11014, 7023, 4, 470.00, 6108, NULL, NULL, '2026-04-23 18:44:23'),

(11015, 7012, 1, 8500.00, 6108, NULL, NULL, '2026-04-23 12:05:24'),

(11016, 7016, 1, 33.00, 6108, NULL, NULL, '2026-04-23 18:58:25'),

(11017, 7017, 4, 115.00, 6108, NULL, NULL, '2026-04-23 13:09:26'),

(11018, 7021, 3, 52.00, 6108, 9006, NULL, '2026-04-23 17:22:27'),

(11019, 7003, 4, 120.00, 6108, NULL, NULL, '2026-04-23 11:58:28'),

(11020, 7032, 4, 58.00, 6108, NULL, NULL, '2026-04-23 10:54:29'),

(11021, 7025, 3, 175.00, 6108, NULL, NULL, '2026-04-23 18:36:30'),

(11022, 7026, 1, 8200.00, 6108, 9007, NULL, '2026-04-23 14:14:31'),

(11023, 7032, 4, 58.00, 6108, NULL, NULL, '2026-04-23 09:15:32'),

(11024, 7001, 5, 30.00, 6108, 9013, NULL, '2026-04-23 11:42:33'),

(11025, 7005, 3, 85.00, 6109, 9002, NULL, '2026-04-24 16:55:00'),

(11026, 7031, 2, 90.00, 6109, NULL, NULL, '2026-04-24 10:43:01'),

(11027, 7005, 3, 85.00, 6109, 9002, NULL, '2026-04-24 10:46:02'),

(11028, 7035, 3, 185.00, 6109, NULL, NULL, '2026-04-24 18:16:03'),

(11029, 7000, 1, 40.00, 6109, 9013, NULL, '2026-04-24 18:31:04'),

(11030, 7029, 4, 12000.00, 6109, 9007, NULL, '2026-04-24 11:25:05'),

(11031, 7020, 2, 105.00, 6109, 9005, NULL, '2026-04-24 16:19:06'),

(11032, 7000, 5, 40.00, 6109, 9013, NULL, '2026-04-24 13:21:07'),

(11033, 7030, 2, 125.00, 6109, NULL, NULL, '2026-04-24 18:51:08'),

(11034, 7025, 5, 175.00, 6109, NULL, NULL, '2026-04-24 15:09:09'),

(11035, 7020, 5, 105.00, 6109, 9005, NULL, '2026-04-24 18:20:10'),

(11036, 7012, 1, 8500.00, 6109, NULL, NULL, '2026-04-24 18:03:11'),

(11037, 7027, 3, 3100.00, 6109, 9008, NULL, '2026-04-24 18:07:12'),

(11038, 7021, 1, 52.00, 6109, 9006, NULL, '2026-04-24 18:04:13'),

(11039, 7034, 5, 45.00, 6109, NULL, NULL, '2026-04-24 15:46:14'),

(11040, 7010, 2, 420.00, 6109, 9003, NULL, '2026-04-24 12:15:15'),

(11041, 7013, 5, 3200.00, 6109, NULL, NULL, '2026-04-24 11:53:16'),

(11042, 7010, 2, 420.00, 6109, 9003, NULL, '2026-04-24 09:41:17'),

(11043, 7005, 4, 85.00, 6109, 9002, NULL, '2026-04-24 10:21:18'),

(11044, 7033, 1, 270.00, 6109, NULL, NULL, '2026-04-24 10:25:19'),

(11045, 7027, 5, 3100.00, 6109, 9008, NULL, '2026-04-24 15:51:20'),

(11046, 7014, 4, 42.00, 6109, NULL, NULL, '2026-04-24 15:44:21'),

(11047, 7007, 4, 55.00, 6109, NULL, NULL, '2026-04-24 11:54:22'),

(11048, 7035, 3, 185.00, 6109, NULL, NULL, '2026-04-24 11:06:23'),

(11049, 7023, 3, 470.00, 6109, NULL, NULL, '2026-04-24 14:11:24'),

(11050, 7035, 4, 185.00, 6109, NULL, NULL, '2026-04-24 13:31:25'),

(11051, 7005, 1, 85.00, 6109, 9002, NULL, '2026-04-24 11:16:26'),

(11052, 7021, 4, 52.00, 6109, 9006, NULL, '2026-04-24 12:14:27'),

(11053, 7033, 3, 270.00, 6109, NULL, NULL, '2026-04-24 10:21:28'),

(11054, 7024, 4, 415.00, 6109, NULL, NULL, '2026-04-24 10:33:29'),

(11055, 7014, 3, 42.00, 6109, NULL, NULL, '2026-04-24 09:56:30'),

(11056, 7032, 5, 58.00, 6109, NULL, NULL, '2026-04-24 09:35:31'),

(11057, 7016, 1, 33.00, 6110, NULL, NULL, '2026-04-25 14:03:00'),

(11058, 7016, 4, 33.00, 6110, NULL, NULL, '2026-04-25 18:06:01'),

(11059, 7000, 5, 40.00, 6110, 9013, NULL, '2026-04-25 10:42:02'),

(11060, 7029, 3, 12000.00, 6110, 9007, NULL, '2026-04-25 17:36:03'),

(11061, 7033, 5, 270.00, 6110, NULL, NULL, '2026-04-25 17:33:04'),

(11062, 7034, 4, 45.00, 6110, NULL, NULL, '2026-04-25 17:41:05'),

(11063, 7000, 2, 40.00, 6110, 9013, NULL, '2026-04-25 13:20:06'),

(11064, 7034, 2, 45.00, 6110, NULL, NULL, '2026-04-25 16:48:07'),

(11065, 7017, 2, 115.00, 6110, NULL, NULL, '2026-04-25 13:40:08'),

(11066, 7032, 4, 58.00, 6110, NULL, NULL, '2026-04-25 15:27:09'),

(11067, 7001, 4, 30.00, 6110, 9013, NULL, '2026-04-25 10:31:10'),

(11068, 7014, 1, 42.00, 6110, NULL, NULL, '2026-04-25 16:06:11'),

(11069, 7029, 3, 12000.00, 6110, 9007, NULL, '2026-04-25 17:30:12'),

(11070, 7009, 5, 480.00, 6110, 9003, NULL, '2026-04-25 15:19:13'),

(11071, 7032, 4, 58.00, 6110, NULL, NULL, '2026-04-25 13:49:14'),

(11072, 7020, 1, 105.00, 6110, 9005, NULL, '2026-04-25 17:53:15'),

(11073, 7001, 1, 30.00, 6110, 9013, NULL, '2026-04-25 12:05:16'),

(11074, 7021, 3, 52.00, 6110, 9006, NULL, '2026-04-25 18:47:17'),

(11075, 7006, 5, 110.00, 6110, 9002, NULL, '2026-04-25 17:11:18'),

(11076, 7020, 3, 105.00, 6110, 9005, NULL, '2026-04-25 09:34:19'),

(11077, 7025, 1, 175.00, 6110, NULL, NULL, '2026-04-25 09:19:20'),

(11078, 7031, 4, 90.00, 6110, NULL, NULL, '2026-04-25 12:22:21'),

(11079, 7024, 5, 415.00, 6110, NULL, NULL, '2026-04-25 09:52:22'),

(11080, 7008, 4, 250.00, 6110, NULL, NULL, '2026-04-25 17:33:23'),

(11081, 7008, 2, 250.00, 6110, NULL, NULL, '2026-04-25 17:23:24'),

(11082, 7027, 1, 3100.00, 6110, 9008, NULL, '2026-04-25 12:06:25'),

(11083, 7031, 4, 90.00, 6110, NULL, NULL, '2026-04-25 11:57:26'),

(11084, 7019, 2, 88.00, 6110, 9011, NULL, '2026-04-25 14:04:27'),

(11085, 7006, 2, 110.00, 6110, 9002, NULL, '2026-04-25 16:13:28'),

(11086, 7002, 5, 35.00, 6110, 9013, NULL, '2026-04-25 18:00:29'),

(11087, 7007, 1, 55.00, 6110, NULL, NULL, '2026-04-25 15:13:30'),

(11088, 7034, 5, 45.00, 6111, NULL, NULL, '2026-04-26 09:30:00'),

(11089, 7003, 4, 120.00, 6111, NULL, NULL, '2026-04-26 10:07:01'),

(11090, 7024, 2, 415.00, 6111, NULL, NULL, '2026-04-26 09:53:02'),

(11091, 7028, 4, 52000.00, 6111, 9009, NULL, '2026-04-26 11:05:03'),

(11092, 7021, 1, 52.00, 6111, 9006, NULL, '2026-04-26 12:27:04'),

(11093, 7003, 5, 120.00, 6111, NULL, NULL, '2026-04-26 14:28:05'),

(11094, 7032, 2, 58.00, 6111, NULL, NULL, '2026-04-26 16:38:06'),

(11095, 7022, 1, 260.00, 6111, 9006, NULL, '2026-04-26 17:49:07'),

(11096, 7028, 2, 52000.00, 6111, 9009, NULL, '2026-04-26 12:46:08'),

(11097, 7005, 3, 85.00, 6111, 9002, NULL, '2026-04-26 09:36:09'),

(11098, 7020, 1, 105.00, 6111, 9005, NULL, '2026-04-26 11:21:10'),

(11099, 7025, 3, 175.00, 6111, NULL, NULL, '2026-04-26 11:22:11'),

(11100, 7022, 4, 260.00, 6111, 9006, NULL, '2026-04-26 12:57:12'),

(11101, 7013, 1, 3200.00, 6111, NULL, NULL, '2026-04-26 15:24:13'),

(11102, 7009, 2, 480.00, 6111, 9003, NULL, '2026-04-26 13:32:14'),

(11103, 7028, 1, 52000.00, 6111, 9009, NULL, '2026-04-26 12:11:15'),

(11104, 7031, 2, 90.00, 6111, NULL, NULL, '2026-04-26 14:42:16'),

(11105, 7031, 4, 90.00, 6111, NULL, NULL, '2026-04-26 09:55:17'),

(11106, 7021, 4, 52.00, 6111, 9006, NULL, '2026-04-26 10:53:18'),

(11107, 7034, 2, 45.00, 6111, NULL, NULL, '2026-04-26 18:33:19'),

(11108, 7014, 3, 42.00, 6111, NULL, NULL, '2026-04-26 17:10:20'),

(11109, 7012, 2, 8500.00, 6111, NULL, NULL, '2026-04-26 17:20:21'),

(11110, 7033, 1, 270.00, 6111, NULL, NULL, '2026-04-26 10:43:22'),

(11111, 7005, 1, 85.00, 6111, 9002, NULL, '2026-04-26 15:33:23'),

(11112, 7008, 5, 250.00, 6111, NULL, NULL, '2026-04-26 09:39:24'),

(11113, 7002, 2, 35.00, 6111, 9013, NULL, '2026-04-26 14:23:25'),

(11114, 7015, 1, 28.00, 6111, NULL, NULL, '2026-04-26 11:57:26'),

(11115, 7006, 1, 110.00, 6111, 9002, NULL, '2026-04-26 12:00:27'),

(11116, 7010, 4, 420.00, 6111, 9003, NULL, '2026-04-26 09:36:28'),

(11117, 7032, 1, 58.00, 6111, NULL, NULL, '2026-04-26 15:49:29'),

(11118, 7003, 5, 120.00, 6111, NULL, NULL, '2026-04-26 10:54:30'),

(11119, 7002, 2, 35.00, 6111, 9013, NULL, '2026-04-26 09:36:31'),

(11120, 7005, 1, 85.00, 6112, 9002, NULL, '2026-04-27 12:13:00'),

(11121, 7020, 3, 105.00, 6112, 9005, NULL, '2026-04-27 17:56:01'),

(11122, 7015, 2, 28.00, 6112, NULL, NULL, '2026-04-27 15:59:02'),

(11123, 7011, 5, 180.00, 6112, NULL, NULL, '2026-04-27 15:11:03'),

(11124, 7027, 4, 3100.00, 6112, 9008, NULL, '2026-04-27 09:44:04'),

(11125, 7033, 2, 270.00, 6112, NULL, NULL, '2026-04-27 15:36:05'),

(11126, 7019, 2, 88.00, 6112, 9011, NULL, '2026-04-27 13:47:06'),

(11127, 7024, 5, 415.00, 6112, NULL, NULL, '2026-04-27 11:41:07'),

(11128, 7009, 4, 480.00, 6112, 9003, NULL, '2026-04-27 18:50:08'),

(11129, 7013, 2, 3200.00, 6112, NULL, NULL, '2026-04-27 11:26:09'),

(11130, 7009, 3, 480.00, 6112, 9003, NULL, '2026-04-27 16:15:10'),

(11131, 7013, 2, 3200.00, 6112, NULL, NULL, '2026-04-27 16:20:11'),

(11132, 7003, 5, 120.00, 6112, NULL, NULL, '2026-04-27 18:33:12'),

(11133, 7028, 1, 52000.00, 6112, 9009, NULL, '2026-04-27 10:50:13'),

(11134, 7019, 1, 88.00, 6112, 9011, NULL, '2026-04-27 10:01:14'),

(11135, 7010, 1, 420.00, 6112, 9003, NULL, '2026-04-27 09:21:15'),

(11136, 7035, 1, 185.00, 6112, NULL, NULL, '2026-04-27 14:59:16'),

(11137, 7035, 3, 185.00, 6112, NULL, NULL, '2026-04-27 12:47:17'),

(11138, 7030, 2, 125.00, 6112, NULL, NULL, '2026-04-27 12:19:18'),

(11139, 7015, 1, 28.00, 6112, NULL, NULL, '2026-04-27 14:39:19'),

(11140, 7008, 3, 250.00, 6112, NULL, NULL, '2026-04-27 18:57:20'),

(11141, 7005, 4, 85.00, 6112, 9002, NULL, '2026-04-27 16:21:21'),

(11142, 7028, 2, 52000.00, 6112, 9009, NULL, '2026-04-27 13:19:22'),

(11143, 7011, 1, 180.00, 6112, NULL, NULL, '2026-04-27 17:10:23'),

(11144, 7030, 2, 125.00, 6112, NULL, NULL, '2026-04-27 11:26:24'),

(11145, 7022, 1, 260.00, 6112, 9006, NULL, '2026-04-27 17:58:25'),

(11146, 7019, 5, 88.00, 6112, 9011, NULL, '2026-04-27 15:10:26'),

(11147, 7012, 5, 8500.00, 6112, NULL, NULL, '2026-04-27 17:40:27'),

(11148, 7007, 4, 55.00, 6112, NULL, NULL, '2026-04-27 13:44:28'),

(11149, 7029, 2, 12000.00, 6112, 9007, NULL, '2026-04-27 10:42:29'),

(11150, 7021, 2, 52.00, 6112, 9006, NULL, '2026-04-27 16:06:30'),

(11151, 7033, 1, 270.00, 6112, NULL, NULL, '2026-04-27 11:56:31'),

(11152, 7016, 4, 33.00, 6112, NULL, NULL, '2026-04-27 16:24:32'),

(11153, 7015, 4, 28.00, 6112, NULL, NULL, '2026-04-27 11:49:33'),

(11154, 7033, 1, 270.00, 6112, NULL, NULL, '2026-04-27 18:44:34'),

(11155, 7032, 3, 58.00, 6112, NULL, NULL, '2026-04-27 16:37:35'),

(11156, 7028, 2, 52000.00, 6113, 9009, NULL, '2026-04-28 16:24:00'),

(11157, 7020, 4, 105.00, 6113, 9005, NULL, '2026-04-28 09:44:01'),

(11158, 7001, 3, 30.00, 6113, 9013, NULL, '2026-04-28 15:21:02'),

(11159, 7012, 3, 8500.00, 6113, NULL, NULL, '2026-04-28 17:54:03'),

(11160, 7023, 4, 470.00, 6113, NULL, NULL, '2026-04-28 15:45:04'),

(11161, 7029, 3, 12000.00, 6113, 9007, NULL, '2026-04-28 11:22:05'),

(11162, 7003, 3, 120.00, 6113, NULL, NULL, '2026-04-28 17:12:06'),

(11163, 7017, 4, 115.00, 6113, NULL, NULL, '2026-04-28 13:17:07'),

(11164, 7032, 1, 58.00, 6113, NULL, NULL, '2026-04-28 16:58:08'),

(11165, 7025, 1, 175.00, 6113, NULL, NULL, '2026-04-28 14:55:09'),

(11166, 7004, 5, 60.00, 6113, NULL, NULL, '2026-04-28 10:01:10'),

(11167, 7033, 2, 270.00, 6113, NULL, NULL, '2026-04-28 10:15:11'),

(11168, 7034, 1, 45.00, 6113, NULL, NULL, '2026-04-28 11:23:12'),

(11169, 7026, 1, 8200.00, 6113, 9007, NULL, '2026-04-28 11:36:13'),

(11170, 7029, 2, 12000.00, 6113, 9007, NULL, '2026-04-28 10:55:14'),

(11171, 7015, 1, 28.00, 6113, NULL, NULL, '2026-04-28 09:46:15'),

(11172, 7008, 1, 250.00, 6113, NULL, NULL, '2026-04-28 14:55:16'),

(11173, 7011, 5, 180.00, 6113, NULL, NULL, '2026-04-28 10:09:17'),

(11174, 7022, 5, 260.00, 6113, 9006, NULL, '2026-04-28 16:40:18'),

(11175, 7029, 3, 12000.00, 6113, 9007, NULL, '2026-04-28 10:39:19'),

(11176, 7006, 1, 110.00, 6113, 9002, NULL, '2026-04-28 09:45:20'),

(11177, 7009, 2, 480.00, 6113, 9003, NULL, '2026-04-28 12:58:21'),

(11178, 7002, 1, 35.00, 6113, 9013, NULL, '2026-04-28 11:05:22'),

(11179, 7031, 1, 90.00, 6113, NULL, NULL, '2026-04-28 09:27:23'),

(11180, 7029, 2, 12000.00, 6113, 9007, NULL, '2026-04-28 12:03:24'),

(11181, 7028, 1, 52000.00, 6113, 9009, NULL, '2026-04-28 15:20:25'),

(11182, 7002, 5, 35.00, 6113, 9013, NULL, '2026-04-28 12:30:26'),

(11183, 7013, 2, 3200.00, 6113, NULL, NULL, '2026-04-28 16:38:27'),

(11184, 7029, 2, 12000.00, 6113, 9007, NULL, '2026-04-28 16:18:28'),

(11185, 7013, 1, 3200.00, 6114, NULL, NULL, '2026-04-29 14:26:00'),

(11186, 7028, 4, 52000.00, 6114, 9009, NULL, '2026-04-29 16:20:01'),

(11187, 7012, 4, 8500.00, 6114, NULL, NULL, '2026-04-29 16:55:02'),

(11188, 7001, 4, 30.00, 6114, 9013, NULL, '2026-04-29 16:09:03'),

(11189, 7002, 2, 35.00, 6114, 9013, NULL, '2026-04-29 15:26:04'),

(11190, 7005, 1, 85.00, 6114, 9002, NULL, '2026-04-29 11:50:05'),

(11191, 7015, 3, 28.00, 6114, NULL, NULL, '2026-04-29 15:55:06'),

(11192, 7002, 2, 35.00, 6114, 9013, NULL, '2026-04-29 15:23:07'),

(11193, 7012, 1, 8500.00, 6114, NULL, NULL, '2026-04-29 15:50:08'),

(11194, 7033, 2, 270.00, 6114, NULL, NULL, '2026-04-29 11:37:09'),

(11195, 7005, 2, 85.00, 6114, 9002, NULL, '2026-04-29 12:06:10'),

(11196, 7001, 1, 30.00, 6114, 9013, NULL, '2026-04-29 15:30:11'),

(11197, 7020, 2, 105.00, 6114, 9005, NULL, '2026-04-29 13:21:12'),

(11198, 7017, 2, 115.00, 6114, NULL, NULL, '2026-04-29 09:31:13'),

(11199, 7024, 4, 415.00, 6114, NULL, NULL, '2026-04-29 11:19:14'),

(11200, 7026, 5, 8200.00, 6114, 9007, NULL, '2026-04-29 13:14:15'),

(11201, 7014, 2, 42.00, 6114, NULL, NULL, '2026-04-29 16:38:16'),

(11202, 7026, 4, 8200.00, 6114, 9007, NULL, '2026-04-29 15:27:17'),

(11203, 7011, 2, 180.00, 6114, NULL, NULL, '2026-04-29 16:42:18'),

(11204, 7027, 1, 3100.00, 6114, 9008, NULL, '2026-04-29 14:06:19'),

(11205, 7004, 1, 60.00, 6114, NULL, NULL, '2026-04-29 14:45:20'),

(11206, 7033, 4, 270.00, 6114, NULL, NULL, '2026-04-29 18:18:21'),

(11207, 7019, 2, 88.00, 6114, 9011, NULL, '2026-04-29 12:33:22'),

(11208, 7027, 4, 3100.00, 6114, 9008, NULL, '2026-04-29 12:26:23'),

(11209, 7003, 4, 120.00, 6114, NULL, NULL, '2026-04-29 09:19:24'),

(11210, 7004, 2, 60.00, 6114, NULL, NULL, '2026-04-29 14:40:25'),

(11211, 7012, 3, 8500.00, 6114, NULL, NULL, '2026-04-29 18:27:26'),

(11212, 7029, 5, 12000.00, 6114, 9007, NULL, '2026-04-29 10:38:27'),

(11213, 7009, 2, 480.00, 6114, 9003, NULL, '2026-04-29 17:18:28'),

(11214, 7008, 3, 250.00, 6114, NULL, NULL, '2026-04-29 14:51:29'),

(11215, 7025, 2, 175.00, 6114, NULL, NULL, '2026-04-29 14:36:30'),

(11216, 7023, 2, 470.00, 6115, NULL, NULL, '2026-04-30 15:27:00'),

(11217, 7012, 1, 8500.00, 6115, NULL, NULL, '2026-04-30 13:16:01'),

(11218, 7021, 2, 52.00, 6115, 9006, NULL, '2026-04-30 11:18:02'),

(11219, 7028, 1, 52000.00, 6115, 9009, NULL, '2026-04-30 09:41:03'),

(11220, 7018, 4, 58.00, 6115, NULL, NULL, '2026-04-30 10:23:04'),

(11221, 7030, 4, 125.00, 6115, NULL, NULL, '2026-04-30 11:28:05'),

(11222, 7029, 4, 12000.00, 6115, 9007, NULL, '2026-04-30 17:10:06'),

(11223, 7018, 5, 58.00, 6115, NULL, NULL, '2026-04-30 16:48:07'),

(11224, 7033, 3, 270.00, 6115, NULL, NULL, '2026-04-30 10:59:08'),

(11225, 7022, 3, 260.00, 6115, 9006, NULL, '2026-04-30 16:17:09'),

(11226, 7025, 2, 175.00, 6115, NULL, NULL, '2026-04-30 18:29:10'),

(11227, 7033, 3, 270.00, 6115, NULL, NULL, '2026-04-30 11:37:11'),

(11228, 7029, 2, 12000.00, 6115, 9007, NULL, '2026-04-30 14:01:12'),

(11229, 7013, 1, 3200.00, 6115, NULL, NULL, '2026-04-30 09:55:13'),

(11230, 7028, 3, 52000.00, 6115, 9009, NULL, '2026-04-30 17:30:14'),

(11231, 7019, 3, 88.00, 6115, 9011, NULL, '2026-04-30 11:20:15'),

(11232, 7028, 4, 52000.00, 6115, 9009, NULL, '2026-04-30 17:01:16'),

(11233, 7034, 4, 45.00, 6115, NULL, NULL, '2026-04-30 14:25:17'),

(11234, 7015, 2, 28.00, 6115, NULL, NULL, '2026-04-30 14:39:18'),

(11235, 7023, 1, 470.00, 6115, NULL, NULL, '2026-04-30 13:20:19'),

(11236, 7016, 5, 33.00, 6115, NULL, NULL, '2026-04-30 18:02:20'),

(11237, 7009, 5, 480.00, 6115, 9003, NULL, '2026-04-30 09:46:21'),

(11238, 7009, 2, 480.00, 6115, 9003, NULL, '2026-04-30 16:04:22'),

(11239, 7032, 1, 58.00, 6115, NULL, NULL, '2026-04-30 11:09:23'),

(11240, 7033, 1, 270.00, 6115, NULL, NULL, '2026-04-30 17:10:24'),

(11241, 7028, 2, 52000.00, 6115, 9009, NULL, '2026-04-30 10:48:25'),

(11242, 7031, 3, 90.00, 6115, NULL, NULL, '2026-04-30 14:21:26'),

(11243, 7005, 1, 85.00, 6115, 9002, NULL, '2026-04-30 15:21:27'),

(11244, 7004, 1, 60.00, 6115, NULL, NULL, '2026-04-30 16:25:28'),

(11245, 7008, 5, 250.00, 6115, NULL, NULL, '2026-04-30 09:33:29'),

(11246, 7026, 4, 8200.00, 6115, 9007, NULL, '2026-04-30 15:44:30'),

(11247, 7006, 2, 110.00, 6115, 9002, NULL, '2026-04-30 17:52:31'),

(11248, 7034, 1, 45.00, 6115, NULL, NULL, '2026-04-30 12:28:32'),

(11249, 7022, 2, 260.00, 6115, 9006, NULL, '2026-04-30 10:48:33'),

(11250, 7013, 3, 3200.00, 6115, NULL, NULL, '2026-04-30 12:15:34'),

(11251, 7030, 1, 125.00, 6116, NULL, NULL, '2026-05-01 09:24:00'),

(11252, 7019, 1, 88.00, 6116, 9011, NULL, '2026-05-01 12:12:01'),

(11253, 7015, 5, 28.00, 6116, NULL, NULL, '2026-05-01 13:53:02'),

(11254, 7017, 2, 115.00, 6116, NULL, NULL, '2026-05-01 18:52:03'),

(11255, 7006, 3, 110.00, 6116, 9002, NULL, '2026-05-01 14:29:04'),

(11256, 7033, 1, 270.00, 6116, NULL, NULL, '2026-05-01 12:36:05'),

(11257, 7000, 3, 40.00, 6116, 9013, NULL, '2026-05-01 12:32:06'),

(11258, 7008, 1, 250.00, 6116, NULL, NULL, '2026-05-01 13:00:07'),

(11259, 7002, 2, 35.00, 6116, 9013, NULL, '2026-05-01 11:55:08'),

(11260, 7017, 3, 115.00, 6116, NULL, NULL, '2026-05-01 12:31:09'),

(11261, 7022, 4, 260.00, 6116, 9006, NULL, '2026-05-01 14:29:10'),

(11262, 7014, 4, 42.00, 6116, NULL, NULL, '2026-05-01 18:48:11'),

(11263, 7026, 2, 8200.00, 6116, 9007, NULL, '2026-05-01 16:30:12'),

(11264, 7011, 5, 180.00, 6116, NULL, NULL, '2026-05-01 18:18:13'),

(11265, 7000, 2, 40.00, 6116, 9013, NULL, '2026-05-01 10:39:14'),

(11266, 7021, 1, 52.00, 6116, 9006, NULL, '2026-05-01 09:54:15'),

(11267, 7032, 1, 58.00, 6116, NULL, NULL, '2026-05-01 18:03:16'),

(11268, 7029, 1, 12000.00, 6116, 9007, NULL, '2026-05-01 13:59:17'),

(11269, 7029, 1, 12000.00, 6116, 9007, NULL, '2026-05-01 13:28:18'),

(11270, 7019, 4, 88.00, 6116, 9011, NULL, '2026-05-01 18:10:19'),

(11271, 7015, 1, 28.00, 6116, NULL, NULL, '2026-05-01 09:23:20'),

(11272, 7009, 2, 480.00, 6116, 9003, NULL, '2026-05-01 12:27:21'),

(11273, 7004, 3, 60.00, 6116, NULL, NULL, '2026-05-01 10:17:22'),

(11274, 7006, 4, 110.00, 6116, 9002, NULL, '2026-05-01 09:19:23'),

(11275, 7009, 1, 480.00, 6116, 9003, NULL, '2026-05-01 10:19:24'),

(11276, 7003, 2, 120.00, 6116, NULL, NULL, '2026-05-01 13:29:25'),

(11277, 7004, 2, 60.00, 6116, NULL, NULL, '2026-05-01 10:58:26'),

(11278, 7011, 1, 180.00, 6116, NULL, NULL, '2026-05-01 16:11:27'),

(11279, 7021, 1, 52.00, 6116, 9006, NULL, '2026-05-01 10:05:28'),

(11280, 7018, 3, 58.00, 6117, NULL, NULL, '2026-05-02 16:28:00'),

(11281, 7006, 5, 110.00, 6117, 9002, NULL, '2026-05-02 11:56:01'),

(11282, 7030, 1, 125.00, 6117, NULL, NULL, '2026-05-02 14:32:02'),

(11283, 7000, 2, 40.00, 6117, 9013, NULL, '2026-05-02 18:21:03'),

(11284, 7022, 5, 260.00, 6117, 9006, NULL, '2026-05-02 11:54:04'),

(11285, 7020, 5, 105.00, 6117, 9005, NULL, '2026-05-02 11:52:05'),

(11286, 7030, 2, 125.00, 6117, NULL, NULL, '2026-05-02 15:05:06'),

(11287, 7005, 4, 85.00, 6117, 9002, NULL, '2026-05-02 10:32:07'),

(11288, 7009, 5, 480.00, 6117, 9003, NULL, '2026-05-02 09:33:08'),

(11289, 7025, 1, 175.00, 6117, NULL, NULL, '2026-05-02 18:00:09'),

(11290, 7000, 3, 40.00, 6117, 9013, NULL, '2026-05-02 17:42:10'),

(11291, 7011, 2, 180.00, 6117, NULL, NULL, '2026-05-02 12:43:11'),

(11292, 7028, 3, 52000.00, 6117, 9009, NULL, '2026-05-02 16:07:12'),

(11293, 7009, 3, 480.00, 6117, 9003, NULL, '2026-05-02 14:35:13'),

(11294, 7035, 4, 185.00, 6117, NULL, NULL, '2026-05-02 17:42:14'),

(11295, 7002, 4, 35.00, 6117, 9013, NULL, '2026-05-02 12:36:15'),

(11296, 7035, 3, 185.00, 6117, NULL, NULL, '2026-05-02 15:44:16'),

(11297, 7000, 1, 40.00, 6117, 9013, NULL, '2026-05-02 12:40:17'),

(11298, 7008, 4, 250.00, 6117, NULL, NULL, '2026-05-02 11:53:18'),

(11299, 7010, 2, 420.00, 6117, 9003, NULL, '2026-05-02 09:57:19'),

(11300, 7000, 5, 40.00, 6117, 9013, NULL, '2026-05-02 10:31:20'),

(11301, 7025, 2, 175.00, 6117, NULL, NULL, '2026-05-02 10:44:21'),

(11302, 7003, 3, 120.00, 6117, NULL, NULL, '2026-05-02 12:48:22'),

(11303, 7025, 4, 175.00, 6117, NULL, NULL, '2026-05-02 13:52:23'),

(11304, 7032, 2, 58.00, 6117, NULL, NULL, '2026-05-02 17:40:24'),

(11305, 7012, 1, 8500.00, 6117, NULL, NULL, '2026-05-02 12:01:25'),

(11306, 7010, 1, 420.00, 6117, 9003, NULL, '2026-05-02 09:18:26'),

(11307, 7031, 1, 90.00, 6117, NULL, NULL, '2026-05-02 12:11:27'),

(11308, 7033, 1, 270.00, 6117, NULL, NULL, '2026-05-02 10:16:28'),

(11309, 7024, 4, 415.00, 6117, NULL, NULL, '2026-05-02 10:27:29'),

(11310, 7032, 3, 58.00, 6117, NULL, NULL, '2026-05-02 15:00:30'),

(11311, 7018, 5, 58.00, 6117, NULL, NULL, '2026-05-02 13:21:31'),

(11312, 7030, 4, 125.00, 6117, NULL, NULL, '2026-05-02 14:13:32'),

(11313, 7022, 3, 260.00, 6117, 9006, NULL, '2026-05-02 15:39:33'),

(11314, 7035, 5, 185.00, 6117, NULL, NULL, '2026-05-02 16:40:34'),

(11315, 7025, 5, 175.00, 6117, NULL, NULL, '2026-05-02 18:02:35'),

(11316, 7029, 4, 12000.00, 6118, 9007, NULL, '2026-05-03 12:00:00'),

(11317, 7029, 4, 12000.00, 6118, 9007, NULL, '2026-05-03 11:49:01'),

(11318, 7016, 4, 33.00, 6118, NULL, NULL, '2026-05-03 09:19:02'),

(11319, 7029, 2, 12000.00, 6118, 9007, NULL, '2026-05-03 12:21:03'),

(11320, 7004, 5, 60.00, 6118, NULL, NULL, '2026-05-03 16:14:04'),

(11321, 7032, 4, 58.00, 6118, NULL, NULL, '2026-05-03 10:06:05'),

(11322, 7022, 2, 260.00, 6118, 9006, NULL, '2026-05-03 11:08:06'),

(11323, 7010, 5, 420.00, 6118, 9003, NULL, '2026-05-03 18:01:07'),

(11324, 7004, 4, 60.00, 6118, NULL, NULL, '2026-05-03 16:23:08'),

(11325, 7014, 4, 42.00, 6118, NULL, NULL, '2026-05-03 09:45:09'),

(11326, 7009, 5, 480.00, 6118, 9003, NULL, '2026-05-03 14:40:10'),

(11327, 7018, 5, 58.00, 6118, NULL, NULL, '2026-05-03 10:26:11'),

(11328, 7026, 4, 8200.00, 6118, 9007, NULL, '2026-05-03 09:17:12'),

(11329, 7020, 4, 105.00, 6118, 9005, NULL, '2026-05-03 17:44:13'),

(11330, 7023, 4, 470.00, 6118, NULL, NULL, '2026-05-03 10:04:14'),

(11331, 7004, 1, 60.00, 6118, NULL, NULL, '2026-05-03 13:56:15'),

(11332, 7016, 3, 33.00, 6118, NULL, NULL, '2026-05-03 16:25:16'),

(11333, 7026, 5, 8200.00, 6118, 9007, NULL, '2026-05-03 12:58:17'),

(11334, 7023, 2, 470.00, 6118, NULL, NULL, '2026-05-03 10:01:18'),

(11335, 7013, 2, 3200.00, 6118, NULL, NULL, '2026-05-03 10:36:19'),

(11336, 7025, 2, 175.00, 6118, NULL, NULL, '2026-05-03 12:28:20'),

(11337, 7024, 5, 415.00, 6118, NULL, NULL, '2026-05-03 14:35:21'),

(11338, 7004, 3, 60.00, 6118, NULL, NULL, '2026-05-03 16:04:22'),

(11339, 7009, 2, 480.00, 6118, 9003, NULL, '2026-05-03 18:26:23'),

(11340, 7012, 1, 8500.00, 6118, NULL, NULL, '2026-05-03 17:02:24'),

(11341, 7014, 2, 42.00, 6118, NULL, NULL, '2026-05-03 12:09:25'),

(11342, 7028, 3, 52000.00, 6118, 9009, NULL, '2026-05-03 11:47:26'),

(11343, 7026, 4, 8200.00, 6118, 9007, NULL, '2026-05-03 09:23:27'),

(11344, 7026, 1, 8200.00, 6118, 9007, NULL, '2026-05-03 17:50:28'),

(11345, 7012, 1, 8500.00, 6118, NULL, NULL, '2026-05-03 10:33:29'),

(11346, 7019, 3, 88.00, 6118, 9011, NULL, '2026-05-03 18:33:30'),

(11347, 7025, 1, 175.00, 6118, NULL, NULL, '2026-05-03 13:56:31'),

(11348, 7005, 2, 85.00, 6118, 9002, NULL, '2026-05-03 14:58:32'),

(11349, 7012, 3, 8500.00, 6119, NULL, NULL, '2026-05-04 17:38:00'),

(11350, 7009, 3, 480.00, 6119, 9003, NULL, '2026-05-04 13:54:01'),

(11351, 7029, 4, 12000.00, 6119, 9007, NULL, '2026-05-04 17:31:02'),

(11352, 7004, 4, 60.00, 6119, NULL, NULL, '2026-05-04 18:44:03'),

(11353, 7001, 5, 30.00, 6119, 9013, NULL, '2026-05-04 18:38:04'),

(11354, 7001, 5, 30.00, 6119, 9013, NULL, '2026-05-04 11:30:05'),

(11355, 7019, 3, 88.00, 6119, 9011, NULL, '2026-05-04 10:44:06'),

(11356, 7030, 4, 125.00, 6119, NULL, NULL, '2026-05-04 14:34:07'),

(11357, 7016, 5, 33.00, 6119, NULL, NULL, '2026-05-04 18:40:08'),

(11358, 7027, 1, 3100.00, 6119, 9008, NULL, '2026-05-04 13:40:09'),

(11359, 7033, 3, 270.00, 6119, NULL, NULL, '2026-05-04 13:55:10'),

(11360, 7019, 3, 88.00, 6119, 9011, NULL, '2026-05-04 18:32:11'),

(11361, 7020, 2, 105.00, 6119, 9005, NULL, '2026-05-04 14:59:12'),

(11362, 7002, 3, 35.00, 6119, 9013, NULL, '2026-05-04 12:36:13'),

(11363, 7032, 2, 58.00, 6119, NULL, NULL, '2026-05-04 14:19:14'),

(11364, 7003, 2, 120.00, 6119, NULL, NULL, '2026-05-04 14:33:15'),

(11365, 7019, 4, 88.00, 6119, 9011, NULL, '2026-05-04 13:16:16'),

(11366, 7023, 5, 470.00, 6119, NULL, NULL, '2026-05-04 15:42:17'),

(11367, 7001, 2, 30.00, 6119, 9013, NULL, '2026-05-04 18:56:18'),

(11368, 7025, 2, 175.00, 6119, NULL, NULL, '2026-05-04 13:12:19'),

(11369, 7015, 3, 28.00, 6119, NULL, NULL, '2026-05-04 17:35:20'),

(11370, 7027, 3, 3100.00, 6119, 9008, NULL, '2026-05-04 12:51:21'),

(11371, 7021, 4, 52.00, 6119, 9006, NULL, '2026-05-04 18:33:22'),

(11372, 7034, 2, 45.00, 6119, NULL, NULL, '2026-05-04 10:46:23'),

(11373, 7033, 3, 270.00, 6119, NULL, NULL, '2026-05-04 12:13:24'),

(11374, 7011, 5, 180.00, 6119, NULL, NULL, '2026-05-04 14:11:25'),

(11375, 7019, 4, 88.00, 6119, 9011, NULL, '2026-05-04 14:15:26'),

(11376, 7012, 4, 8500.00, 6119, NULL, NULL, '2026-05-04 16:45:27'),

(11377, 7031, 3, 90.00, 6119, NULL, NULL, '2026-05-04 18:29:28'),

(11378, 7014, 5, 42.00, 6119, NULL, NULL, '2026-05-04 14:09:29'),

(11379, 7018, 3, 58.00, 6119, NULL, NULL, '2026-05-04 18:04:30'),

(11380, 7002, 3, 35.00, 6119, 9013, NULL, '2026-05-04 10:24:31'),

(11381, 7007, 5, 55.00, 6120, NULL, NULL, '2026-05-05 18:17:00'),

(11382, 7020, 4, 105.00, 6120, 9005, NULL, '2026-05-05 10:06:01'),

(11383, 7008, 2, 250.00, 6120, NULL, NULL, '2026-05-05 15:14:02'),

(11384, 7018, 2, 58.00, 6120, NULL, NULL, '2026-05-05 16:39:03'),

(11385, 7011, 2, 180.00, 6120, NULL, NULL, '2026-05-05 11:58:04'),

(11386, 7029, 2, 12000.00, 6120, 9007, NULL, '2026-05-05 13:06:05'),

(11387, 7029, 1, 12000.00, 6120, 9007, NULL, '2026-05-05 12:42:06'),

(11388, 7006, 3, 110.00, 6120, 9002, NULL, '2026-05-05 15:37:07'),

(11389, 7009, 5, 480.00, 6120, 9003, NULL, '2026-05-05 15:28:08'),

(11390, 7033, 2, 270.00, 6120, NULL, NULL, '2026-05-05 12:06:09'),

(11391, 7020, 1, 105.00, 6120, 9005, NULL, '2026-05-05 15:45:10'),

(11392, 7034, 4, 45.00, 6120, NULL, NULL, '2026-05-05 16:09:11'),

(11393, 7014, 4, 42.00, 6120, NULL, NULL, '2026-05-05 18:48:12'),

(11394, 7018, 4, 58.00, 6120, NULL, NULL, '2026-05-05 09:34:13'),

(11395, 7028, 3, 52000.00, 6120, 9009, NULL, '2026-05-05 12:56:14'),

(11396, 7025, 4, 175.00, 6120, NULL, NULL, '2026-05-05 15:50:15'),

(11397, 7029, 5, 12000.00, 6120, 9007, NULL, '2026-05-05 14:20:16'),

(11398, 7031, 1, 90.00, 6120, NULL, NULL, '2026-05-05 16:32:17'),

(11399, 7031, 5, 90.00, 6120, NULL, NULL, '2026-05-05 15:53:18'),

(11400, 7032, 4, 58.00, 6120, NULL, NULL, '2026-05-05 18:13:19'),

(11401, 7012, 3, 8500.00, 6120, NULL, NULL, '2026-05-05 11:45:20'),

(11402, 7020, 1, 105.00, 6120, 9005, NULL, '2026-05-05 18:53:21'),

(11403, 7019, 4, 88.00, 6120, 9011, NULL, '2026-05-05 11:50:22'),

(11404, 7000, 4, 40.00, 6120, 9013, NULL, '2026-05-05 12:13:23'),

(11405, 7002, 3, 35.00, 6120, 9013, NULL, '2026-05-05 14:25:24'),

(11406, 7012, 3, 8500.00, 6120, NULL, NULL, '2026-05-05 12:45:25'),

(11407, 7004, 3, 60.00, 6120, NULL, NULL, '2026-05-05 12:24:26'),

(11408, 7010, 5, 420.00, 6120, 9003, NULL, '2026-05-05 16:01:27'),

(11409, 7010, 5, 420.00, 6120, 9003, NULL, '2026-05-05 12:41:28'),

(11410, 7002, 1, 35.00, 6120, 9013, NULL, '2026-05-05 16:45:29'),

(11411, 7008, 2, 250.00, 6121, NULL, NULL, '2026-05-06 17:59:00'),

(11412, 7003, 2, 120.00, 6121, NULL, NULL, '2026-05-06 12:50:01'),

(11413, 7007, 1, 55.00, 6121, NULL, NULL, '2026-05-06 14:54:02'),

(11414, 7028, 2, 52000.00, 6121, 9009, NULL, '2026-05-06 13:32:03'),

(11415, 7015, 1, 28.00, 6121, NULL, NULL, '2026-05-06 17:32:04'),

(11416, 7010, 1, 420.00, 6121, 9003, NULL, '2026-05-06 15:08:05'),

(11417, 7008, 2, 250.00, 6121, NULL, NULL, '2026-05-06 09:30:06'),

(11418, 7002, 2, 35.00, 6121, 9013, NULL, '2026-05-06 11:15:07'),

(11419, 7010, 5, 420.00, 6121, 9003, NULL, '2026-05-06 14:36:08'),

(11420, 7008, 3, 250.00, 6121, NULL, NULL, '2026-05-06 16:15:09'),

(11421, 7033, 4, 270.00, 6121, NULL, NULL, '2026-05-06 11:45:10'),

(11422, 7020, 1, 105.00, 6121, 9005, NULL, '2026-05-06 12:10:11'),

(11423, 7016, 5, 33.00, 6121, NULL, NULL, '2026-05-06 09:04:12'),

(11424, 7005, 4, 85.00, 6121, 9002, NULL, '2026-05-06 11:00:13'),

(11425, 7023, 3, 470.00, 6121, NULL, NULL, '2026-05-06 16:33:14'),

(11426, 7009, 4, 480.00, 6121, 9003, NULL, '2026-05-06 15:35:15'),

(11427, 7009, 5, 480.00, 6121, 9003, NULL, '2026-05-06 15:56:16'),

(11428, 7006, 5, 110.00, 6121, 9002, NULL, '2026-05-06 16:41:17'),

(11429, 7012, 5, 8500.00, 6121, NULL, NULL, '2026-05-06 14:50:18'),

(11430, 7019, 5, 88.00, 6121, 9011, NULL, '2026-05-06 18:45:19'),

(11431, 7011, 4, 180.00, 6121, NULL, NULL, '2026-05-06 13:33:20'),

(11432, 7015, 4, 28.00, 6121, NULL, NULL, '2026-05-06 11:32:21'),

(11433, 7005, 4, 85.00, 6121, 9002, NULL, '2026-05-06 11:51:22'),

(11434, 7008, 1, 250.00, 6121, NULL, NULL, '2026-05-06 12:04:23'),

(11435, 7018, 5, 58.00, 6121, NULL, NULL, '2026-05-06 14:53:24'),

(11436, 7012, 3, 8500.00, 6121, NULL, NULL, '2026-05-06 10:38:25'),

(11437, 7018, 4, 58.00, 6121, NULL, NULL, '2026-05-06 15:24:26'),

(11438, 7025, 3, 175.00, 6121, NULL, NULL, '2026-05-06 14:01:27'),

(11439, 7004, 3, 60.00, 6121, NULL, NULL, '2026-05-06 16:12:28'),

(11440, 7000, 1, 40.00, 6121, 9013, NULL, '2026-05-06 12:27:29'),

(11441, 7011, 2, 180.00, 6121, NULL, NULL, '2026-05-06 16:55:30'),

(11442, 7010, 5, 420.00, 6121, 9003, NULL, '2026-05-06 11:41:31'),

(11443, 7019, 3, 88.00, 6121, 9011, NULL, '2026-05-06 15:15:32'),

(11444, 7010, 2, 420.00, 6121, 9003, NULL, '2026-05-06 09:57:33'),

(11445, 7021, 2, 52.00, 6122, 9006, NULL, '2026-05-07 09:02:00'),

(11446, 7001, 3, 30.00, 6122, 9013, NULL, '2026-05-07 09:08:01'),

(11447, 7009, 2, 480.00, 6122, 9003, NULL, '2026-05-07 15:36:02'),

(11448, 7003, 2, 120.00, 6122, NULL, NULL, '2026-05-07 15:51:03'),

(11449, 7009, 2, 480.00, 6122, 9003, NULL, '2026-05-07 15:35:04'),

(11450, 7028, 5, 52000.00, 6122, 9009, NULL, '2026-05-07 13:58:05'),

(11451, 7014, 2, 42.00, 6122, NULL, NULL, '2026-05-07 09:04:06'),

(11452, 7003, 2, 120.00, 6122, NULL, NULL, '2026-05-07 09:16:07'),

(11453, 7017, 4, 115.00, 6122, NULL, NULL, '2026-05-07 10:14:08'),

(11454, 7002, 4, 35.00, 6122, 9013, NULL, '2026-05-07 11:59:09'),

(11455, 7009, 4, 480.00, 6122, 9003, NULL, '2026-05-07 10:05:10'),

(11456, 7029, 4, 12000.00, 6122, 9007, NULL, '2026-05-07 14:39:11'),

(11457, 7005, 3, 85.00, 6122, 9002, NULL, '2026-05-07 16:16:12'),

(11458, 7016, 5, 33.00, 6122, NULL, NULL, '2026-05-07 17:35:13'),

(11459, 7014, 3, 42.00, 6122, NULL, NULL, '2026-05-07 14:33:14'),

(11460, 7001, 2, 30.00, 6122, 9013, NULL, '2026-05-07 18:33:15'),

(11461, 7009, 3, 480.00, 6122, 9003, NULL, '2026-05-07 18:49:16'),

(11462, 7032, 2, 58.00, 6122, NULL, NULL, '2026-05-07 12:52:17'),

(11463, 7007, 1, 55.00, 6122, NULL, NULL, '2026-05-07 15:30:18'),

(11464, 7032, 3, 58.00, 6122, NULL, NULL, '2026-05-07 14:32:19'),

(11465, 7004, 3, 60.00, 6122, NULL, NULL, '2026-05-07 16:46:20'),

(11466, 7030, 4, 125.00, 6122, NULL, NULL, '2026-05-07 09:37:21'),

(11467, 7028, 3, 52000.00, 6122, 9009, NULL, '2026-05-07 13:06:22'),

(11468, 7004, 2, 60.00, 6122, NULL, NULL, '2026-05-07 17:14:23'),

(11469, 7013, 2, 3200.00, 6122, NULL, NULL, '2026-05-07 12:29:24'),

(11470, 7028, 2, 52000.00, 6122, 9009, NULL, '2026-05-07 10:44:25'),

(11471, 7005, 5, 85.00, 6122, 9002, NULL, '2026-05-07 17:23:26'),

(11472, 7024, 4, 415.00, 6122, NULL, NULL, '2026-05-07 15:26:27'),

(11473, 7013, 5, 3200.00, 6122, NULL, NULL, '2026-05-07 14:19:28'),

(11474, 7017, 1, 115.00, 6122, NULL, NULL, '2026-05-07 12:10:29'),

(11475, 7022, 5, 260.00, 6122, 9006, NULL, '2026-05-07 16:59:30'),

(11476, 7013, 1, 3200.00, 6122, NULL, NULL, '2026-05-07 14:59:31'),

(11477, 7018, 1, 58.00, 6122, NULL, NULL, '2026-05-07 15:25:32'),

(11478, 7035, 4, 185.00, 6122, NULL, NULL, '2026-05-07 11:26:33'),

(11479, 7004, 4, 60.00, 6122, NULL, NULL, '2026-05-07 09:21:34'),

(11480, 7018, 3, 58.00, 6122, NULL, NULL, '2026-05-07 10:19:35'),

(11481, 7027, 4, 3100.00, 6123, 9008, NULL, '2026-05-08 14:32:00'),

(11482, 7024, 3, 415.00, 6123, NULL, NULL, '2026-05-08 13:41:01'),

(11483, 7008, 4, 250.00, 6123, NULL, NULL, '2026-05-08 15:51:02'),

(11484, 7034, 2, 45.00, 6123, NULL, NULL, '2026-05-08 13:42:03'),

(11485, 7004, 3, 60.00, 6123, NULL, NULL, '2026-05-08 12:15:04'),

(11486, 7026, 4, 8200.00, 6123, 9007, NULL, '2026-05-08 11:45:05'),

(11487, 7035, 2, 185.00, 6123, NULL, NULL, '2026-05-08 09:05:06'),

(11488, 7004, 1, 60.00, 6123, NULL, NULL, '2026-05-08 18:56:07'),

(11489, 7025, 1, 175.00, 6123, NULL, NULL, '2026-05-08 11:06:08'),

(11490, 7009, 4, 480.00, 6123, 9003, NULL, '2026-05-08 11:09:09'),

(11491, 7009, 1, 480.00, 6123, 9003, NULL, '2026-05-08 13:49:10'),

(11492, 7003, 3, 120.00, 6123, NULL, NULL, '2026-05-08 14:37:11'),

(11493, 7001, 2, 30.00, 6123, 9013, NULL, '2026-05-08 16:27:12'),

(11494, 7007, 4, 55.00, 6123, NULL, NULL, '2026-05-08 10:59:13'),

(11495, 7013, 5, 3200.00, 6123, NULL, NULL, '2026-05-08 18:19:14'),

(11496, 7005, 2, 85.00, 6123, 9002, NULL, '2026-05-08 16:41:15'),

(11497, 7034, 1, 45.00, 6123, NULL, NULL, '2026-05-08 14:10:16'),

(11498, 7002, 4, 35.00, 6123, 9013, NULL, '2026-05-08 12:22:17'),

(11499, 7016, 1, 33.00, 6123, NULL, NULL, '2026-05-08 09:02:18'),

(11500, 7005, 3, 85.00, 6123, 9002, NULL, '2026-05-08 15:11:19'),

(11501, 7008, 4, 250.00, 6123, NULL, NULL, '2026-05-08 16:42:20'),

(11502, 7013, 4, 3200.00, 6123, NULL, NULL, '2026-05-08 14:28:21'),

(11503, 7004, 2, 60.00, 6123, NULL, NULL, '2026-05-08 14:47:22'),

(11504, 7033, 4, 270.00, 6123, NULL, NULL, '2026-05-08 14:58:23'),

(11505, 7025, 5, 175.00, 6123, NULL, NULL, '2026-05-08 11:00:24'),

(11506, 7020, 2, 105.00, 6123, 9005, NULL, '2026-05-08 13:26:25'),

(11507, 7031, 1, 90.00, 6123, NULL, NULL, '2026-05-08 16:56:26'),

(11508, 7020, 3, 105.00, 6123, 9005, NULL, '2026-05-08 11:02:27'),

(11509, 7010, 2, 420.00, 6123, 9003, NULL, '2026-05-08 12:32:28'),

(11510, 7015, 5, 28.00, 6123, NULL, NULL, '2026-05-08 16:17:29'),

(11511, 7025, 2, 175.00, 6123, NULL, NULL, '2026-05-08 11:26:30'),

(11512, 7032, 1, 58.00, 6123, NULL, NULL, '2026-05-08 09:40:31'),

(11513, 7027, 3, 3100.00, 6123, 9008, NULL, '2026-05-08 14:51:32'),

(11514, 7001, 5, 30.00, 6123, 9013, NULL, '2026-05-08 14:21:33'),

(11515, 7028, 1, 52000.00, 6123, 9009, NULL, '2026-05-08 10:30:34'),

(11516, 7005, 5, 85.00, 6123, 9002, NULL, '2026-05-08 12:13:35'),

(11517, 7020, 4, 105.00, 6124, 9005, NULL, '2026-05-09 09:06:00'),

(11518, 7028, 2, 52000.00, 6124, 9009, NULL, '2026-05-09 13:10:01'),

(11519, 7033, 3, 270.00, 6124, NULL, NULL, '2026-05-09 13:26:02'),

(11520, 7006, 2, 110.00, 6124, 9002, NULL, '2026-05-09 15:13:03'),

(11521, 7022, 2, 260.00, 6124, 9006, NULL, '2026-05-09 14:06:04'),

(11522, 7023, 3, 470.00, 6124, NULL, NULL, '2026-05-09 13:34:05'),

(11523, 7016, 5, 33.00, 6124, NULL, NULL, '2026-05-09 10:04:06'),

(11524, 7011, 2, 180.00, 6124, NULL, NULL, '2026-05-09 10:54:07'),

(11525, 7003, 1, 120.00, 6124, NULL, NULL, '2026-05-09 12:04:08'),

(11526, 7002, 3, 35.00, 6124, 9013, NULL, '2026-05-09 11:07:09'),

(11527, 7011, 4, 180.00, 6124, NULL, NULL, '2026-05-09 14:07:10'),

(11528, 7015, 5, 28.00, 6124, NULL, NULL, '2026-05-09 17:29:11'),

(11529, 7020, 5, 105.00, 6124, 9005, NULL, '2026-05-09 10:30:12'),

(11530, 7004, 5, 60.00, 6124, NULL, NULL, '2026-05-09 13:50:13'),

(11531, 7029, 1, 12000.00, 6124, 9007, NULL, '2026-05-09 14:50:14'),

(11532, 7032, 1, 58.00, 6124, NULL, NULL, '2026-05-09 14:11:15'),

(11533, 7026, 4, 8200.00, 6124, 9007, NULL, '2026-05-09 12:34:16'),

(11534, 7015, 3, 28.00, 6124, NULL, NULL, '2026-05-09 09:58:17'),

(11535, 7032, 5, 58.00, 6124, NULL, NULL, '2026-05-09 10:04:18'),

(11536, 7029, 2, 12000.00, 6124, 9007, NULL, '2026-05-09 11:21:19'),

(11537, 7023, 2, 470.00, 6124, NULL, NULL, '2026-05-09 17:52:20'),

(11538, 7025, 5, 175.00, 6124, NULL, NULL, '2026-05-09 12:30:21'),

(11539, 7032, 3, 58.00, 6124, NULL, NULL, '2026-05-09 09:21:22'),

(11540, 7034, 4, 45.00, 6124, NULL, NULL, '2026-05-09 15:06:23'),

(11541, 7035, 5, 185.00, 6124, NULL, NULL, '2026-05-09 15:13:24'),

(11542, 7000, 2, 40.00, 6124, 9013, NULL, '2026-05-09 12:39:25'),

(11543, 7012, 4, 8500.00, 6124, NULL, NULL, '2026-05-09 18:47:26'),

(11544, 7023, 1, 470.00, 6124, NULL, NULL, '2026-05-09 12:53:27'),

(11545, 7019, 4, 88.00, 6124, 9011, NULL, '2026-05-09 17:49:28'),

(11546, 7009, 4, 480.00, 6124, 9003, NULL, '2026-05-09 15:20:29'),

(11547, 7010, 3, 420.00, 6124, 9003, NULL, '2026-05-09 12:57:30'),

(11548, 7006, 1, 110.00, 6124, 9002, NULL, '2026-05-09 09:28:31'),

(11549, 7032, 2, 58.00, 6124, NULL, NULL, '2026-05-09 09:36:32'),

(11550, 7003, 3, 120.00, 6124, NULL, NULL, '2026-05-09 09:42:33'),

(11551, 7033, 3, 270.00, 6124, NULL, NULL, '2026-05-09 14:26:34'),

(11552, 7006, 1, 110.00, 6124, 9002, NULL, '2026-05-09 14:55:35');

update purchase_list pl join 
(select purchase_list_id,sum(quantity * price_at_purchase) total 
from purchase_list_item group by purchase_list_id) pli_totals on pl.id=pli_totals.purchase_list_id 
set pl.total_amount=pli_totals.total;


INSERT INTO price_history (id, inventory_item_id, price, type, recorded_at)

VALUES

(30000, 7000, 40, 'MANUAL', '2025-11-01 08:00:00'),

(30001, 7000, 35, 'MANUAL', '2025-12-15 08:00:00'),

(30002, 7000, 32, 'PROMOTION', '2026-01-10 08:00:00'),

(30003, 7000, 24, 'MANUAL', '2026-02-05 08:00:00'),

(30004, 7000, 32, 'PROMOTION', '2026-03-01 08:00:00'),

(30005, 7000, 28, 'MANUAL', '2026-04-01 08:00:00'),

(30006, 7000, 32, 'PROMOTION', '2026-05-01 08:00:00'),

(30007, 7001, 30, 'MANUAL', '2025-11-01 08:00:00'),

(30008, 7001, 30, 'MANUAL', '2025-12-01 08:00:00'),

(30009, 7001, 32, 'MANUAL', '2026-02-01 08:00:00'),

(30010, 7001, 30, 'PROMOTION', '2026-03-15 08:00:00'),

(30011, 7001, 27, 'MANUAL', '2026-04-10 08:00:00'),

(30012, 7002, 35, 'MANUAL', '2025-11-01 08:00:00'),

(30013, 7002, 38, 'MANUAL', '2025-12-20 08:00:00'),

(30014, 7002, 36, 'PROMOTION', '2026-01-20 08:00:00'),

(30015, 7002, 31, 'MANUAL', '2026-02-20 08:00:00'),

(30016, 7002, 36, 'PROMOTION', '2026-03-15 08:00:00'),

(30017, 7002, 32, 'MANUAL', '2026-04-20 08:00:00'),

(30018, 7003, 120, 'MANUAL', '2025-11-01 08:00:00'),

(30019, 7003, 130, 'MANUAL', '2025-12-15 08:00:00'),

(30020, 7003, 125, 'PROMOTION', '2026-01-20 08:00:00'),

(30021, 7003, 115, 'MANUAL', '2026-02-20 08:00:00'),

(30022, 7003, 120, 'PROMOTION', '2026-03-10 08:00:00'),

(30023, 7003, 112, 'MANUAL', '2026-04-01 08:00:00'),

(30024, 7003, 120, 'PROMOTION', '2026-05-01 08:00:00'),

(30025, 7004, 60, 'MANUAL', '2025-11-01 08:00:00'),

(30026, 7004, 65, 'MANUAL', '2025-12-15 08:00:00'),

(30027, 7004, 60, 'PROMOTION', '2026-01-28 08:00:00'),

(30028, 7004, 50, 'MANUAL', '2026-03-05 08:00:00'),

(30029, 7004, 60, 'PROMOTION', '2026-04-06 08:00:00'),

(30030, 7004, 52, 'MANUAL', '2026-05-06 08:00:00'),

(30031, 7005, 85, 'MANUAL', '2025-11-01 08:00:00'),

(30032, 7005, 80, 'MANUAL', '2025-12-01 08:00:00'),

(30033, 7005, 82, 'PROMOTION', '2026-01-15 08:00:00'),

(30034, 7005, 75, 'MANUAL', '2026-02-10 08:00:00'),

(30035, 7005, 82, 'PROMOTION', '2026-03-05 08:00:00'),

(30036, 7005, 77, 'MANUAL', '2026-04-15 08:00:00'),

(30037, 7005, 82, 'PROMOTION', '2026-05-01 08:00:00'),

(30038, 7006, 110, 'MANUAL', '2025-11-01 08:00:00'),

(30039, 7006, 115, 'MANUAL', '2025-12-15 08:00:00'),

(30040, 7006, 110, 'PROMOTION', '2026-01-10 08:00:00'),

(30041, 7006, 100, 'MANUAL', '2026-02-05 08:00:00'),

(30042, 7006, 110, 'PROMOTION', '2026-03-01 08:00:00'),

(30043, 7006, 101, 'MANUAL', '2026-04-01 08:00:00'),

(30044, 7006, 110, 'PROMOTION', '2026-05-01 08:00:00'),

(30045, 7007, 55, 'MANUAL', '2025-11-01 08:00:00'),

(30046, 7007, 60, 'MANUAL', '2025-12-01 08:00:00'),

(30047, 7007, 57, 'PROMOTION', '2026-01-15 08:00:00'),

(30048, 7007, 52, 'MANUAL', '2026-02-10 08:00:00'),

(30049, 7007, 57, 'PROMOTION', '2026-03-10 08:00:00'),

(30050, 7007, 53, 'MANUAL', '2026-04-10 08:00:00'),

(30051, 7007, 57, 'PROMOTION', '2026-05-05 08:00:00'),

(30052, 7008, 250, 'MANUAL', '2025-11-01 08:00:00'),

(30053, 7008, 260, 'MANUAL', '2025-12-01 08:00:00'),

(30054, 7008, 250, 'PROMOTION', '2026-02-15 08:00:00'),

(30055, 7008, 235, 'MANUAL', '2026-03-15 08:00:00'),

(30056, 7008, 250, 'PROMOTION', '2026-04-18 08:00:00'),

(30057, 7008, 238, 'MANUAL', '2026-05-01 08:00:00'),

(30058, 7009, 480, 'MANUAL', '2025-11-01 08:00:00'),

(30059, 7009, 500, 'MANUAL', '2025-12-10 08:00:00'),

(30060, 7009, 490, 'PROMOTION', '2026-01-20 08:00:00'),

(30061, 7009, 470, 'MANUAL', '2026-02-15 08:00:00'),

(30062, 7009, 490, 'PROMOTION', '2026-03-20 08:00:00'),

(30063, 7009, 468, 'MANUAL', '2026-04-20 08:00:00'),

(30064, 7009, 490, 'PROMOTION', '2026-05-01 08:00:00'),

(30065, 7010, 420, 'MANUAL', '2025-11-01 08:00:00'),

(30066, 7010, 450, 'MANUAL', '2025-12-15 08:00:00'),

(30067, 7010, 440, 'PROMOTION', '2026-01-20 08:00:00'),

(30068, 7010, 420, 'MANUAL', '2026-02-20 08:00:00'),

(30069, 7010, 435, 'PROMOTION', '2026-03-20 08:00:00'),

(30070, 7010, 417, 'MANUAL', '2026-04-05 08:00:00'),

(30071, 7011, 180, 'MANUAL', '2025-11-01 08:00:00'),

(30072, 7011, 200, 'MANUAL', '2025-12-20 08:00:00'),

(30073, 7011, 195, 'PROMOTION', '2026-01-15 08:00:00'),

(30074, 7011, 186, 'MANUAL', '2026-02-20 08:00:00'),

(30075, 7011, 195, 'PROMOTION', '2026-03-20 08:00:00'),

(30076, 7011, 186, 'MANUAL', '2026-04-15 08:00:00'),

(30077, 7011, 195, 'PROMOTION', '2026-05-05 08:00:00'),

(30078, 7012, 8500, 'MANUAL', '2025-11-01 08:00:00'),

(30079, 7012, 9000, 'MANUAL', '2025-12-10 08:00:00'),

(30080, 7012, 8700, 'MANUAL', '2026-01-15 08:00:00'),

(30081, 7012, 8500, 'PROMOTION', '2026-02-20 08:00:00'),

(30082, 7012, 8200, 'MANUAL', '2026-03-25 08:00:00'),

(30083, 7012, 8500, 'PROMOTION', '2026-04-20 08:00:00'),

(30084, 7012, 7790, 'MANUAL', '2026-05-01 08:00:00'),

(30085, 7013, 3200, 'MANUAL', '2025-11-01 08:00:00'),

(30086, 7013, 3500, 'MANUAL', '2025-12-01 08:00:00'),

(30087, 7013, 3400, 'MANUAL', '2026-01-10 08:00:00'),

(30088, 7013, 3300, 'PROMOTION', '2026-02-10 08:00:00'),

(30089, 7013, 3140, 'MANUAL', '2026-03-15 08:00:00'),

(30090, 7013, 3300, 'PROMOTION', '2026-04-18 08:00:00'),

(30091, 7013, 3140, 'MANUAL', '2026-05-01 08:00:00'),

(30092, 7014, 42, 'MANUAL', '2025-11-01 08:00:00'),

(30093, 7014, 44, 'MANUAL', '2025-12-15 08:00:00'),

(30094, 7014, 42, 'PROMOTION', '2026-01-10 08:00:00'),

(30095, 7014, 38, 'MANUAL', '2026-02-05 08:00:00'),

(30096, 7014, 42, 'PROMOTION', '2026-03-01 08:00:00'),

(30097, 7014, 39, 'MANUAL', '2026-04-02 08:00:00'),

(30098, 7015, 28, 'MANUAL', '2025-11-01 08:00:00'),

(30099, 7015, 30, 'MANUAL', '2025-12-01 08:00:00'),

(30100, 7015, 28, 'MANUAL', '2026-02-01 08:00:00'),

(30101, 7015, 26, 'PROMOTION', '2026-03-15 08:00:00'),

(30102, 7015, 24, 'MANUAL', '2026-04-11 08:00:00'),

(30103, 7016, 33, 'MANUAL', '2025-11-01 08:00:00'),

(30104, 7016, 40, 'MANUAL', '2025-12-10 08:00:00'),

(30105, 7016, 35, 'PROMOTION', '2026-01-05 08:00:00'),

(30106, 7016, 31, 'MANUAL', '2026-02-15 08:00:00'),

(30107, 7016, 35, 'PROMOTION', '2026-03-15 08:00:00'),

(30108, 7016, 31, 'MANUAL', '2026-04-10 08:00:00'),

(30109, 7017, 115, 'MANUAL', '2025-11-01 08:00:00'),

(30110, 7017, 120, 'MANUAL', '2025-12-15 08:00:00'),

(30111, 7017, 115, 'PROMOTION', '2026-02-20 08:00:00'),

(30112, 7017, 108, 'MANUAL', '2026-03-20 08:00:00'),

(30113, 7017, 115, 'PROMOTION', '2026-04-21 08:00:00'),

(30114, 7017, 107, 'MANUAL', '2026-05-01 08:00:00'),

(30115, 7018, 58, 'MANUAL', '2025-11-01 08:00:00'),

(30116, 7018, 61, 'MANUAL', '2025-12-15 08:00:00'),

(30117, 7018, 58, 'PROMOTION', '2026-01-28 08:00:00'),

(30118, 7018, 53, 'MANUAL', '2026-03-05 08:00:00'),

(30119, 7018, 58, 'PROMOTION', '2026-04-22 08:00:00'),

(30120, 7018, 54, 'MANUAL', '2026-05-06 08:00:00'),

(30121, 7019, 88, 'MANUAL', '2025-11-01 08:00:00'),

(30122, 7019, 91, 'MANUAL', '2025-12-20 08:00:00'),

(30123, 7019, 94, 'MANUAL', '2026-02-01 08:00:00'),

(30124, 7019, 97, 'PROMOTION', '2026-03-15 08:00:00'),

(30125, 7019, 92, 'MANUAL', '2026-04-20 08:00:00'),

(30126, 7019, 97, 'PROMOTION', '2026-05-01 08:00:00'),

(30127, 7020, 105, 'MANUAL', '2025-11-01 08:00:00'),

(30128, 7020, 115, 'MANUAL', '2025-12-15 08:00:00'),

(30129, 7020, 112, 'PROMOTION', '2026-01-10 08:00:00'),

(30130, 7020, 105, 'MANUAL', '2026-02-05 08:00:00'),

(30131, 7020, 112, 'PROMOTION', '2026-03-01 08:00:00'),

(30132, 7020, 102, 'MANUAL', '2026-04-01 08:00:00'),

(30133, 7020, 112, 'PROMOTION', '2026-05-01 08:00:00'),

(30134, 7021, 52, 'MANUAL', '2025-11-01 08:00:00'),

(30135, 7021, 60, 'MANUAL', '2025-12-01 08:00:00'),

(30136, 7021, 58, 'PROMOTION', '2026-01-15 08:00:00'),

(30137, 7021, 53, 'MANUAL', '2026-02-10 08:00:00'),

(30138, 7021, 58, 'PROMOTION', '2026-03-10 08:00:00'),

(30139, 7021, 54, 'MANUAL', '2026-04-10 08:00:00'),

(30140, 7021, 58, 'PROMOTION', '2026-05-05 08:00:00'),

(30141, 7022, 260, 'MANUAL', '2025-11-01 08:00:00'),

(30142, 7022, 270, 'MANUAL', '2025-12-01 08:00:00'),

(30143, 7022, 260, 'PROMOTION', '2026-02-15 08:00:00'),

(30144, 7022, 250, 'MANUAL', '2026-03-15 08:00:00'),

(30145, 7022, 260, 'PROMOTION', '2026-04-19 08:00:00'),

(30146, 7022, 250, 'MANUAL', '2026-05-01 08:00:00'),

(30147, 7023, 470, 'MANUAL', '2025-11-01 08:00:00'),

(30148, 7023, 490, 'MANUAL', '2025-12-10 08:00:00'),

(30149, 7023, 480, 'PROMOTION', '2026-01-20 08:00:00'),

(30150, 7023, 460, 'MANUAL', '2026-02-15 08:00:00'),

(30151, 7023, 480, 'PROMOTION', '2026-03-20 08:00:00'),

(30152, 7023, 461, 'MANUAL', '2026-04-20 08:00:00'),

(30153, 7024, 415, 'MANUAL', '2025-11-01 08:00:00'),

(30154, 7024, 440, 'MANUAL', '2025-12-15 08:00:00'),

(30155, 7024, 430, 'PROMOTION', '2026-01-20 08:00:00'),

(30156, 7024, 415, 'MANUAL', '2026-02-20 08:00:00'),

(30157, 7024, 430, 'PROMOTION', '2026-03-28 08:00:00'),

(30158, 7024, 415, 'MANUAL', '2026-04-05 08:00:00'),

(30159, 7025, 175, 'MANUAL', '2025-11-01 08:00:00'),

(30160, 7025, 190, 'MANUAL', '2025-12-20 08:00:00'),

(30161, 7025, 185, 'PROMOTION', '2026-02-20 08:00:00'),

(30162, 7025, 177, 'MANUAL', '2026-03-20 08:00:00'),

(30163, 7025, 185, 'PROMOTION', '2026-04-14 08:00:00'),

(30164, 7025, 178, 'MANUAL', '2026-05-01 08:00:00'),

(30165, 7026, 8200, 'MANUAL', '2025-11-01 08:00:00'),

(30166, 7026, 9500, 'MANUAL', '2025-12-10 08:00:00'),

(30167, 7026, 9100, 'MANUAL', '2026-01-15 08:00:00'),

(30168, 7026, 8800, 'MANUAL', '2026-02-20 08:00:00'),

(30169, 7026, 8500, 'MANUAL', '2026-03-15 08:00:00'),

(30170, 7026, 8200, 'PROMOTION', '2026-04-01 08:00:00'),

(30171, 7026, 7790, 'MANUAL', '2026-05-01 08:00:00'),

(30172, 7027, 3100, 'MANUAL', '2025-11-01 08:00:00'),

(30173, 7027, 3600, 'MANUAL', '2025-12-15 08:00:00'),

(30174, 7027, 3400, 'MANUAL', '2026-01-20 08:00:00'),

(30175, 7027, 3300, 'MANUAL', '2026-02-15 08:00:00'),

(30176, 7027, 3200, 'PROMOTION', '2026-03-15 08:00:00'),

(30177, 7027, 3045, 'MANUAL', '2026-04-17 08:00:00'),

(30178, 7027, 3200, 'PROMOTION', '2026-05-05 08:00:00'),

(30179, 7028, 52000, 'MANUAL', '2025-11-01 08:00:00'),

(30180, 7028, 58000, 'MANUAL', '2025-12-01 08:00:00'),

(30181, 7028, 56000, 'MANUAL', '2025-12-26 08:00:00'),

(30182, 7028, 55000, 'MANUAL', '2026-01-15 08:00:00'),

(30183, 7028, 54000, 'MANUAL', '2026-03-01 08:00:00'),

(30184, 7028, 52000, 'PROMOTION', '2026-04-10 08:00:00'),

(30185, 7028, 49400, 'MANUAL', '2026-05-01 08:00:00'),

(30186, 7029, 12000, 'MANUAL', '2025-11-01 08:00:00'),

(30187, 7029, 14000, 'MANUAL', '2025-12-01 08:00:00'),

(30188, 7029, 13500, 'MANUAL', '2026-01-15 08:00:00'),

(30189, 7029, 13000, 'MANUAL', '2026-02-15 08:00:00'),

(30190, 7029, 12500, 'MANUAL', '2026-03-15 08:00:00'),

(30191, 7029, 12000, 'PROMOTION', '2026-04-12 08:00:00'),

(30192, 7029, 11400, 'MANUAL', '2026-05-01 08:00:00'),

(30193, 7030, 125, 'MANUAL', '2025-11-01 08:00:00'),

(30194, 7030, 135, 'MANUAL', '2025-12-15 08:00:00'),

(30195, 7030, 130, 'MANUAL', '2026-01-20 08:00:00'),

(30196, 7030, 127, 'MANUAL', '2026-02-20 08:00:00'),

(30197, 7030, 124, 'MANUAL', '2026-03-22 08:00:00'),

(30198, 7031, 90, 'MANUAL', '2025-11-01 08:00:00'),

(30199, 7031, 92, 'MANUAL', '2025-12-01 08:00:00'),

(30200, 7031, 95, 'MANUAL', '2026-02-01 08:00:00'),

(30201, 7031, 98, 'MANUAL', '2026-04-16 08:00:00'),

(30202, 7032, 58, 'MANUAL', '2025-11-01 08:00:00'),

(30203, 7032, 63, 'MANUAL', '2025-12-01 08:00:00'),

(30204, 7032, 61, 'MANUAL', '2026-01-15 08:00:00'),

(30205, 7032, 60, 'PROMOTION', '2026-03-01 08:00:00'),

(30206, 7032, 58, 'MANUAL', '2026-04-08 08:00:00'),

(30207, 7033, 270, 'MANUAL', '2025-11-01 08:00:00'),

(30208, 7033, 280, 'MANUAL', '2025-12-01 08:00:00'),

(30209, 7033, 270, 'PROMOTION', '2026-02-15 08:00:00'),

(30210, 7033, 260, 'MANUAL', '2026-03-15 08:00:00'),

(30211, 7033, 270, 'PROMOTION', '2026-04-20 08:00:00'),

(30212, 7033, 262, 'MANUAL', '2026-05-01 08:00:00'),

(30213, 7034, 45, 'MANUAL', '2025-11-01 08:00:00'),

(30214, 7034, 50, 'MANUAL', '2025-12-15 08:00:00'),

(30215, 7034, 47, 'PROMOTION', '2026-01-10 08:00:00'),

(30216, 7034, 45, 'MANUAL', '2026-02-10 08:00:00'),

(30217, 7034, 47, 'MANUAL', '2026-03-19 08:00:00'),

(30218, 7035, 185, 'MANUAL', '2025-11-01 08:00:00'),

(30219, 7035, 190, 'MANUAL', '2025-12-20 08:00:00'),

(30220, 7035, 185, 'PROMOTION', '2026-01-15 08:00:00'),

(30221, 7035, 180, 'MANUAL', '2026-02-20 08:00:00'),

(30222, 7035, 185, 'MANUAL', '2026-03-30 08:00:00');

-- ─── 7. INVENTORY CHANGE LOG ────────────────────────────────────────

INSERT INTO inventory_change_log

  (id, inventory_item_id, old_stock, old_price, new_stock, new_price, recorded_at)

VALUES

(40000,7000,80,35,130,40,'2026-03-15 08:00:00'),

(40001,7000,130,40,160,40,'2026-04-01 08:00:00'),

(40002,7001,150,28,210,30,'2026-04-10 09:00:00'),

(40003,7002,50,32,85,35,'2026-04-20 10:00:00'),

(40004,7003,80,130,62,120,'2026-03-15 08:00:00'),

(40005,7005,100,80,155,85,'2026-04-25 07:00:00'),

(40006,7006,50,115,72,110,'2026-03-10 08:00:00'),

(40007,7007,60,55,105,55,'2026-04-22 08:00:00'),

(40008,7008,20,260,42,250,'2026-04-18 09:00:00'),

(40009,7009,30,500,58,480,'2026-03-25 08:00:00'),

(40010,7010,40,450,67,420,'2026-04-05 08:00:00'),

(40011,7011,50,200,83,180,'2026-04-15 08:00:00'),

(40012,7012,10,8800,22,8500,'2026-04-20 08:00:00'),

(40013,7013,15,3500,16,3200,'2026-03-15 08:00:00'),

(40014,7014,60,40,105,42,'2026-04-02 08:00:00'),

(40015,7015,100,26,185,28,'2026-04-11 09:00:00'),

(40016,7016,60,30,92,33,'2026-03-18 10:00:00'),

(40017,7017,40,120,77,115,'2026-04-21 08:00:00'),

(40018,7018,70,55,112,58,'2026-04-22 08:00:00'),

(40019,7019,80,85,143,88,'2026-04-24 07:00:00'),

(40020,7020,40,115,63,105,'2026-03-12 08:00:00'),

(40021,7021,80,58,125,52,'2026-04-23 08:00:00'),

(40022,7022,20,270,32,260,'2026-04-19 09:00:00'),

(40023,7023,40,490,73,470,'2026-04-20 08:00:00'),

(40024,7024,30,440,58,415,'2026-03-28 08:00:00'),

(40025,7025,50,185,88,175,'2026-04-14 08:00:00'),

(40026,7026,15,9200,26,8200,'2026-04-19 08:00:00'),

(40027,7027,10,3400,19,3100,'2026-04-17 08:00:00'),

(40028,7028,8,55000,11,52000,'2026-04-10 08:00:00'),

(40029,7029,8,13000,13,12000,'2026-04-12 08:00:00'),

(40030,7030,30,130,53,125,'2026-03-22 08:00:00'),

(40031,7031,50,88,82,90,'2026-04-16 08:00:00'),

(40032,7032,30,60,63,58,'2026-04-08 08:00:00'),

(40033,7033,15,280,27,270,'2026-04-20 09:00:00'),

(40034,7034,40,50,73,45,'2026-03-19 08:00:00'),

(40035,7035,30,190,57,185,'2026-03-30 08:00:00');


ALTER TABLE inventory_item
  ADD COLUMN packaging_type VARCHAR(50),
  ADD COLUMN is_recyclable BOOLEAN,
  ADD COLUMN sustainability_score INT,
  ADD COLUMN eco_label VARCHAR(50);

-- Tomato (Biodegradable, 95/75/52)
UPDATE inventory_item SET packaging_type = 'Biodegradable', is_recyclable = TRUE, sustainability_score = 95, eco_label = 'Organic' WHERE id = 7000;
UPDATE inventory_item SET packaging_type = 'Biodegradable', is_recyclable = TRUE, sustainability_score = 75, eco_label = 'Organic' WHERE id = 7014;
UPDATE inventory_item SET packaging_type = 'Biodegradable', is_recyclable = TRUE, sustainability_score = 52, eco_label = 'Recyclable' WHERE id = 7034;

-- Potato (Biodegradable, 90/70/50)
UPDATE inventory_item SET packaging_type = 'Biodegradable', is_recyclable = TRUE, sustainability_score = 90, eco_label = 'Organic' WHERE id = 7001;
UPDATE inventory_item SET packaging_type = 'Biodegradable', is_recyclable = TRUE, sustainability_score = 50, eco_label = 'Recyclable' WHERE id = 7015;


-- Onion (Biodegradable, 92/72/51)
UPDATE inventory_item SET packaging_type = 'Biodegradable', is_recyclable = TRUE, sustainability_score = 92, eco_label = 'Organic' WHERE id = 7002;
UPDATE inventory_item SET packaging_type = 'Biodegradable', is_recyclable = TRUE, sustainability_score = 51, eco_label = 'Recyclable' WHERE id = 7016;


-- Apple (Biodegradable, 88/68/50)
UPDATE inventory_item SET packaging_type = 'Biodegradable', is_recyclable = TRUE, sustainability_score = 88, eco_label = 'Organic' WHERE id = 7003;
UPDATE inventory_item SET packaging_type = 'Biodegradable', is_recyclable = TRUE, sustainability_score = 68, eco_label = 'Recyclable' WHERE id = 7017;
UPDATE inventory_item SET packaging_type = 'Biodegradable', is_recyclable = TRUE, sustainability_score = 50, eco_label = 'Recyclable' WHERE id = 7013;

-- Banana (Biodegradable, 85/65/50)
UPDATE inventory_item SET packaging_type = 'Biodegradable', is_recyclable = TRUE, sustainability_score = 85, eco_label = 'Organic' WHERE id = 7014;
UPDATE inventory_item SET packaging_type = 'Biodegradable', is_recyclable = TRUE, sustainability_score = 50, eco_label = 'Recyclable' WHERE id = 7018;

-- Milk 1L (Plastic, 35/25/18)
UPDATE inventory_item SET packaging_type = 'Plastic', is_recyclable = FALSE, sustainability_score = 35, eco_label = 'None' WHERE id = 7005;
UPDATE inventory_item SET packaging_type = 'Plastic', is_recyclable = FALSE, sustainability_score = 25, eco_label = 'None' WHERE id = 7019;
UPDATE inventory_item SET packaging_type = 'Plastic', is_recyclable = FALSE, sustainability_score = 18, eco_label = 'None' WHERE id = 7031;

-- Butter 500g (Cardboard, 65/50/32)
UPDATE inventory_item SET packaging_type = 'Cardboard', is_recyclable = TRUE, sustainability_score = 65, eco_label = 'Recyclable' WHERE id = 7006;
UPDATE inventory_item SET packaging_type = 'Cardboard', is_recyclable = TRUE, sustainability_score = 32, eco_label = 'None' WHERE id = 7020;

-- Bread (Plastic, 32/24/16)
UPDATE inventory_item SET packaging_type = 'Plastic', is_recyclable = FALSE, sustainability_score = 32, eco_label = 'None' WHERE id = 7007;
UPDATE inventory_item SET packaging_type = 'Plastic', is_recyclable = FALSE, sustainability_score = 24, eco_label = 'None' WHERE id = 7021;
UPDATE inventory_item SET packaging_type = 'Plastic', is_recyclable = FALSE, sustainability_score = 16, eco_label = 'None' WHERE id = 7032;

-- Cake (Cardboard, 62/48/33)
UPDATE inventory_item SET packaging_type = 'Cardboard', is_recyclable = TRUE, sustainability_score = 62, eco_label = 'Recyclable' WHERE id = 7008;
UPDATE inventory_item SET packaging_type = 'Cardboard', is_recyclable = TRUE, sustainability_score = 48, eco_label = 'Recyclable' WHERE id = 7022;
UPDATE inventory_item SET packaging_type = 'Cardboard', is_recyclable = TRUE, sustainability_score = 33, eco_label = 'None' WHERE id = 7033;

-- Rice 5kg (Plastic, 33/25/18)
UPDATE inventory_item SET packaging_type = 'Plastic', is_recyclable = FALSE, sustainability_score = 33, eco_label = 'None' WHERE id = 7009;
UPDATE inventory_item SET packaging_type = 'Plastic', is_recyclable = FALSE, sustainability_score = 25, eco_label = 'None' WHERE id = 7023;

-- Wheat Flour 5kg (Plastic, 30/23/16)
UPDATE inventory_item SET packaging_type = 'Plastic', is_recyclable = FALSE, sustainability_score = 30, eco_label = 'None' WHERE id = 7010;
UPDATE inventory_item SET packaging_type = 'Plastic', is_recyclable = FALSE, sustainability_score = 16, eco_label = 'None' WHERE id = 7024;

-- Sunflower Oil 1L (Plastic, 32/24/17)
UPDATE inventory_item SET packaging_type = 'Plastic', is_recyclable = FALSE, sustainability_score = 32, eco_label = 'None' WHERE id = 7011;
UPDATE inventory_item SET packaging_type = 'Plastic', is_recyclable = FALSE, sustainability_score = 24, eco_label = 'None' WHERE id = 7025;
UPDATE inventory_item SET packaging_type = 'Plastic', is_recyclable = FALSE, sustainability_score = 17, eco_label = 'None' WHERE id = 7035;

-- Samsung Microwave (Cardboard, 58/45/30)
UPDATE inventory_item SET packaging_type = 'Cardboard', is_recyclable = TRUE, sustainability_score = 58, eco_label = 'Recyclable' WHERE id = 7012;
UPDATE inventory_item SET packaging_type = 'Cardboard', is_recyclable = TRUE, sustainability_score = 30, eco_label = 'None' WHERE id = 7026;

-- JBL Speaker (Cardboard, 55/43/29)
UPDATE inventory_item SET packaging_type = 'Cardboard', is_recyclable = TRUE, sustainability_score = 43, eco_label = 'Recyclable' WHERE id = 7013;
UPDATE inventory_item SET packaging_type = 'Cardboard', is_recyclable = TRUE, sustainability_score = 29, eco_label = 'None' WHERE id = 7027;

-- LG TV 55inch (Cardboard, 52/41/28)
UPDATE inventory_item SET packaging_type = 'Cardboard', is_recyclable = TRUE, sustainability_score = 52, eco_label = 'Recyclable' WHERE id = 7028;

-- Panasonic Sound Bar (Cardboard, 54/42/29)
UPDATE inventory_item SET packaging_type = 'Cardboard', is_recyclable = TRUE, sustainability_score = 29, eco_label = 'None' WHERE id = 7029;



INSERT INTO inventory_item
(id, product_id, store_id, price, stock, promotion_id, created_at, updated_at, stock_updated_at, rating, packaging_type, is_recyclable, sustainability_score, eco_label)
VALUES
-- Weekly Essentials - Eggs Pack of 12 (3016)
(7039, 3016, 4000, 90, 400, null, NOW(), NOW(), '2026-05-06 08:00:00', NULL, 'Egg Carton', 1, 92, 'Free Range'),
(7040, 3016, 4001, 92, 380, null, NOW(), NOW(), '2026-05-07 08:00:00', NULL, 'Egg Carton', 1, 92, 'Free Range'),
(7041, 3016, 4002, 88, 420, null, NOW(), NOW(), '2026-05-08 08:00:00', NULL, 'Egg Carton', 1, 92, 'Free Range'),

-- Party Supplies - Potato Chips (3017)
(7042, 3017, 4000, 50, 500, null, NOW(), NOW(), '2026-05-07 08:00:00', NULL, 'Plastic Bag', 0, 40, 'None'),
(7043, 3017, 4001, 52, 480, null, NOW(), NOW(), '2026-05-08 08:00:00', NULL, 'Plastic Bag', 0, 40, 'None'),
(7044, 3017, 4002, 49, 510, null, NOW(), NOW(), '2026-05-09 08:00:00', NULL, 'Plastic Bag', 0, 40, 'None'),

-- Party Supplies - Cola Drink 2L (3018)
(7045, 3018, 4000, 120, 350, null, NOW(), NOW(), '2026-05-08 08:00:00', NULL, 'Plastic Bottle', 0, 20, 'None'),
(7046, 3018, 4001, 122, 340, null, NOW(), NOW(), '2026-05-09 08:00:00', NULL, 'Plastic Bottle', 0, 20, 'None'),
(7047, 3018, 4002, 118, 360, null, NOW(), NOW(), '2026-05-10 08:00:00', NULL, 'Plastic Bottle', 0, 20, 'None');


CREATE TABLE recipe (
   id INT AUTO_INCREMENT PRIMARY KEY,
   name VARCHAR(255),
   description TEXT,
   ingredients TEXT,
   nutrition_info VARCHAR(500),
   prep_time INT,
   servings INT,
   created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE pantry_items (
   id INT AUTO_INCREMENT PRIMARY KEY,
   user_id INT,
   product_id INT,
   quantity INT,
   unit VARCHAR(50),
   created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
   FOREIGN KEY (user_id) REFERENCES user(id),
   FOREIGN KEY (product_id) REFERENCES product(id)
);

ALTER TABLE pantry_items ADD COLUMN custom_item_name VARCHAR(100);

-- Sample recipes
INSERT INTO recipe (name, description, ingredients, nutrition_info, prep_time, servings) VALUES
('Tomato Soup', 'Classic homemade tomato soup', 'Tomato,Onion,Butter,Salt,Pepper', 'Calories:150,Protein:3g,Carbs:20g', 30, 4),
('Banana Smoothie', 'Healthy banana smoothie', 'Banana,Milk,Sugar', 'Calories:200,Protein:5g,Carbs:35g', 5, 2),
('Aloo Sabzi', 'Simple potato curry', 'Potato,Onion,Tomato,Oil,Spices', 'Calories:250,Protein:4g,Carbs:40g', 20, 3),
('Vegetable Stir Fry', 'Quick stir fry', 'Onion,Tomato,Oil,Salt', 'Calories:120,Protein:2g,Carbs:15g', 15, 2),
('Banana Pancakes', 'Healthy pancakes', 'Banana,Milk,Flour,Butter,Egg', 'Calories:300,Protein:8g,Carbs:45g', 20, 4),
('Rice Khichdi', 'Comfort food khichdi', 'Rice 5kg,Onion,Oil,Salt,Spices', 'Calories:280,Protein:6g,Carbs:50g', 25, 3),
('Bread Toast', 'Simple breakfast toast', 'Bread,Butter', 'Calories:180,Protein:4g,Carbs:28g', 5, 2),
('Onion Pakoda', 'Crispy onion fritters', 'Onion,Flour,Oil,Salt,Spices', 'Calories:220,Protein:4g,Carbs:30g', 15, 4);

INSERT INTO recipe (id, name, description, ingredients, nutrition_info, prep_time, servings) VALUES

(9, 'Apple Smoothie', 'Fresh apple drink', 'Apple,Milk,Sugar', 'Calories:80,Protein:0g,Carbs:21g', 10, 2),

(10, 'Apple Salad', 'Healthy fruit salad', 'Apple,Honey,Lemon', 'Calories:72,Protein:0g,Carbs:19g', 10, 2),

(11, 'Potato Fry', 'Crispy potato fry', 'Potato,Oil,Salt,Spices', 'Calories:150,Protein:2g,Carbs:35g', 20, 2),

(12, 'Milk Oatmeal', 'Healthy oatmeal', 'Milk 1L,Oats,Sugar', 'Calories:120,Protein:6g,Carbs:15g', 15, 2),

(13, 'Butter Chicken', 'Classic butter chicken', 'Butter 500g,Chicken,Spices,Tomato', 'Calories:320,Protein:25g,Carbs:10g', 40, 4),

(14, 'Cake Recipe', 'Simple homemade cake', 'Cake,Flour,Egg,Butter 500g,Sugar', 'Calories:350,Protein:5g,Carbs:55g', 60, 8),

(15, 'Rice Pulao', 'Simple rice dish', 'Rice 5kg,Onion,Oil,Salt,Spices', 'Calories:200,Protein:4g,Carbs:45g', 30, 3),

(16, 'Wheat Roti', 'Homemade roti', 'Wheat Flour 5kg,Water,Salt', 'Calories:120,Protein:4g,Carbs:25g', 20, 4),

(17, 'Stir Fry Oil', 'Quick veggie stir fry', 'Sunflower Oil 1L,Onion,Salt,Spices', 'Calories:90,Protein:1g,Carbs:5g', 15, 2),

(18, 'Bread Sandwich', 'Simple sandwich', 'Bread,Butter 500g,Tomato,Onion', 'Calories:250,Protein:7g,Carbs:35g', 10, 2);



ALTER TABLE recipe ADD COLUMN recipe_steps TEXT;

UPDATE recipe SET recipe_steps = 'Step 1: Boil tomatoes. Step 2: Saute onions and butter. Step 3: Blend together. Step 4: Season with salt and pepper. Step 5: Serve hot.' WHERE id = 1;

UPDATE recipe SET recipe_steps = 'Step 1: Blend banana with milk. Step 2: Add sugar to taste. Step 3: Serve chilled.' WHERE id = 2;

UPDATE recipe SET recipe_steps = 'Step 1: Boil potatoes. Step 2: Saute onion and tomato in oil. Step 3: Add spices. Step 4: Mix in potatoes. Step 5: Serve with roti.' WHERE id = 3;

UPDATE recipe SET recipe_steps = 'Step 1: Heat oil. Step 2: Add onion and tomato. Step 3: Add salt. Step 4: Stir fry on high heat. Step 5: Serve hot.' WHERE id = 4;

UPDATE recipe SET recipe_steps = 'Step 1: Mix banana and milk. Step 2: Add flour and egg. Step 3: Add butter. Step 4: Cook on pan. Step 5: Serve warm.' WHERE id = 5;

UPDATE recipe SET recipe_steps = 'Step 1: Wash rice. Step 2: Saute onion in oil. Step 3: Add spices. Step 4: Add rice and water. Step 5: Cook until done.' WHERE id = 6;

UPDATE recipe SET recipe_steps = 'Step 1: Toast bread. Step 2: Spread butter. Step 3: Serve warm.' WHERE id = 7;

UPDATE recipe SET recipe_steps = 'Step 1: Slice onions. Step 2: Mix with flour and spices. Step 3: Deep fry in oil. Step 4: Serve hot.' WHERE id = 8;

UPDATE recipe SET recipe_steps = 'Step 1: Blend apple with milk. Step 2: Add sugar. Step 3: Serve chilled.' WHERE id = 9;

UPDATE recipe SET recipe_steps = 'Step 1: Slice apple. Step 2: Drizzle honey. Step 3: Add lemon juice. Step 4: Toss and serve.' WHERE id = 10;

UPDATE recipe SET recipe_steps = 'Step 1: Cut potatoes. Step 2: Heat oil. Step 3: Fry potatoes. Step 4: Add salt and spices. Step 5: Serve hot.' WHERE id = 11;

UPDATE recipe SET recipe_steps = 'Step 1: Heat milk. Step 2: Add oats. Step 3: Stir and cook. Step 4: Add sugar. Step 5: Serve warm.' WHERE id = 12;

UPDATE recipe SET recipe_steps = 'Step 1: Marinate chicken. Step 2: Cook in butter. Step 3: Add spices and tomato. Step 4: Simmer. Step 5: Serve with rice.' WHERE id = 13;

UPDATE recipe SET recipe_steps = 'Step 1: Mix flour and egg. Step 2: Add butter and sugar. Step 3: Bake at 180C for 30 mins. Step 4: Cool and serve.' WHERE id = 14;

UPDATE recipe SET recipe_steps = 'Step 1: Wash rice. Step 2: Saute onion in oil. Step 3: Add spices. Step 4: Cook rice. Step 5: Serve hot.' WHERE id = 15;

UPDATE recipe SET recipe_steps = 'Step 1: Knead wheat flour with water. Step 2: Roll into flat circles. Step 3: Cook on tawa. Step 4: Serve hot.' WHERE id = 16;

UPDATE recipe SET recipe_steps = 'Step 1: Heat sunflower oil. Step 2: Add onion. Step 3: Add salt and spices. Step 4: Stir fry. Step 5: Serve.' WHERE id = 17;

UPDATE recipe SET recipe_steps = 'Step 1: Toast bread. Step 2: Spread butter. Step 3: Add tomato and onion slices. Step 4: Serve.' WHERE id = 18;


CREATE TABLE template_shopping_list(    id INT AUTO_INCREMENT,    user_id INT NOT NULL,    name VARCHAR(30),    tag VARCHAR(20),    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,    CONSTRAINT pk_template_shopping_list    PRIMARY KEY(id),    CONSTRAINT fk_template_shopping_list_user    FOREIGN KEY(user_id)    REFERENCES user(id) ); ALTER TABLE template_shopping_list AUTO_INCREMENT = 8000;


CREATE TABLE template_shopping_list_item(    id INT AUTO_INCREMENT,    template_shopping_list_id INT,    product_id INT,    quantity INT,    notification_threshold INT DEFAULT 0,    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,    CONSTRAINT pk_template_shopping_list_item    PRIMARY KEY(id),    CONSTRAINT fk_template_shopping_list_item_template    FOREIGN KEY(template_shopping_list_id)    REFERENCES template_shopping_list(id),    CONSTRAINT fk_template_shopping_list_item_product    FOREIGN KEY(product_id)    REFERENCES product(id) ); ALTER TABLE template_shopping_list_item AUTO_INCREMENT = 9000;


INSERT INTO template_shopping_list (user_id, name, tag) VALUES (1002, 'Weekly Essentials', 'WEEKLY'), (1002, 'Party Supplies', 'PARTY');


INSERT INTO template_shopping_list_item (template_shopping_list_id, product_id, quantity) VALUES (8000, 3000, 2), (8000, 3001, 1), (8000, 3002, 12), (8001, 3017, 5), (8001, 3018, 3);


INSERT INTO template_shopping_list (user_id, name, tag)
VALUES 
(1003, 'Weekly Essentials', 'WEEKLY'),
(1003, 'Party Supplies', 'PARTY');

INSERT INTO template_shopping_list_item (template_shopping_list_id, product_id, quantity)
VALUES 
(8002, 3000, 2),
(8002, 3001, 1),
(8002, 3002, 12),
(8003, 3017, 5),
(8003, 3018, 3);

-- User 1004
INSERT INTO template_shopping_list (user_id, name, tag)
VALUES 
(1004, 'Weekly Essentials', 'WEEKLY'),
(1004, 'Party Supplies', 'PARTY');

INSERT INTO template_shopping_list_item (template_shopping_list_id, product_id, quantity)
VALUES 
(8004, 3000, 2),
(8004, 3001, 1),
(8004, 3002, 12),
(8005, 3017, 5),
(8005, 3018, 3);

-- User 1005
INSERT INTO template_shopping_list (user_id, name, tag)
VALUES 
(1005, 'Weekly Essentials', 'WEEKLY'),
(1005, 'Party Supplies', 'PARTY');

INSERT INTO template_shopping_list_item (template_shopping_list_id, product_id, quantity)
VALUES 
(8006, 3000, 2),
(8006, 3001, 1),
(8006, 3002, 12),
(8007, 3017, 5),
(8007, 3018, 3);

-- User 1006
INSERT INTO template_shopping_list (user_id, name, tag)
VALUES 
(1006, 'Weekly Essentials', 'WEEKLY'),
(1006, 'Party Supplies', 'PARTY');

INSERT INTO template_shopping_list_item (template_shopping_list_id, product_id, quantity)
VALUES 
(8008, 3000, 2),
(8008, 3001, 1),
(8008, 3002, 12),
(8009, 3017, 5),
(8009, 3018, 3);

ALTER TABLE shopping_list
ADD COLUMN is_recurring BOOLEAN DEFAULT FALSE,
ADD COLUMN recurring_type VARCHAR(20),
ADD COLUMN recurring_frequency INT DEFAULT 0,
ADD COLUMN next_notification_date DATETIME;


CREATE TABLE recurring_list_history (

   id INT AUTO_INCREMENT PRIMARY KEY,

   shopping_list_id INT NOT NULL,

   recurring_type_old VARCHAR(20),

   recurring_type_new VARCHAR(20),

   recurring_count_old INT,

   recurring_count_new INT,

   is_recurring_old BOOLEAN,

   is_recurring_new BOOLEAN,

   modified_at DATETIME DEFAULT CURRENT_TIMESTAMP,

   CONSTRAINT fk_history_list
   FOREIGN KEY (shopping_list_id)
   REFERENCES shopping_list(id)

);

alter table notification
add shopping_list_id int;

alter table notification
add constraint fk_notification_shopping_list
foreign key (shopping_list_id)
references shopping_list(id);

INSERT INTO budget(user_id,budget_amount,budget_type) VALUES
(1002,0,'WEEKLY'),
(1003,0,'WEEKLY'),
(1004,0,'WEEKLY'),
(1005,0,'WEEKLY'),
(1006,0,'WEEKLY');



commit;

