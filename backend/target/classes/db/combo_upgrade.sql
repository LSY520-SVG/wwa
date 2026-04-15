ALTER TABLE combo ADD COLUMN IF NOT EXISTS combo_type VARCHAR(30) NOT NULL DEFAULT '单人餐';
ALTER TABLE combo ADD COLUMN IF NOT EXISTS person_count INT NOT NULL DEFAULT 1;
ALTER TABLE combo ADD COLUMN IF NOT EXISTS original_price DECIMAL(10,2) NULL;
ALTER TABLE combo ADD COLUMN IF NOT EXISTS sold_count INT NOT NULL DEFAULT 0;

INSERT INTO combo (id, name, combo_type, person_count, price, original_price, stock, sold_count, image_url, description, status, created_at, updated_at) VALUES
(5001, '烧腊双拼饭套餐', '单人餐', 1, 45.00, 56.00, 999, 428, '/uploads/dishes/combo_shaola.jpg', '叉烧拼烧肉 + 米饭 + 例汤 + 冻柠茶，经典烧腊一人食，实惠饱腹。', 'ON_SALE', NOW(), NOW()),
(5002, '粤式点心双人餐', '双人餐', 2, 68.00, 88.00, 999, 236, '/uploads/dishes/combo_dimsum.jpg', '虾饺皇 + 鲜虾烧卖 + 叉烧包 + 蛋挞 + 丝袜奶茶，适合双人下午茶。', 'ON_SALE', NOW(), NOW()),
(5003, '煲仔饭暖心套餐', '单人餐', 1, 58.00, 72.00, 999, 312, '/uploads/dishes/combo_bozai.jpg', '腊味煲仔饭 + 老火靓汤 + 双皮奶，一煲饭一盅汤一碗甜品，滋味暖心。', 'ON_SALE', NOW(), NOW()),
(5004, '海鲜欢聚套餐', '多人餐', 4, 298.00, 368.00, 120, 186, '/uploads/dishes/combo_seafood.jpg', '蒜蓉蒸扇贝 + 白灼虾 + 清蒸石斑鱼 + 老火靓汤 + 清炒菜心 + 虾仁炒饭，适合多人聚餐。', 'ON_SALE', NOW(), NOW()),
(5005, '烧味双人套餐', '双人餐', 2, 128.00, 156.00, 220, 165, '/uploads/dishes/combo_shaola.jpg', '蜜汁叉烧、脆皮烧肉、老火靓汤和两份主食组成的双人套餐。', 'ON_SALE', NOW(), NOW()),
(5006, '家庭欢聚套餐', '多人餐', 4, 238.00, 288.00, 160, 132, '/uploads/dishes/combo_seafood.jpg', '白切鸡、干炒牛河、虾饺皇、老火靓汤和饮品组合，适合家庭到店聚餐。', 'ON_SALE', NOW(), NOW()),
(5007, '午市快享单人餐', '单人餐', 1, 39.00, 49.00, 320, 268, '/uploads/dishes/combo_bozai.jpg', '午市高频单人套餐，含主食、热汤和饮品，适合工作日快速用餐。', 'ON_SALE', NOW(), NOW())
ON DUPLICATE KEY UPDATE
name = VALUES(name),
combo_type = VALUES(combo_type),
person_count = VALUES(person_count),
price = VALUES(price),
original_price = VALUES(original_price),
stock = VALUES(stock),
sold_count = VALUES(sold_count),
image_url = VALUES(image_url),
description = VALUES(description),
status = VALUES(status),
updated_at = NOW();

INSERT INTO combo_item (id, combo_id, dish_id, quantity, created_at, updated_at) VALUES
(60001, 5001, 2004, 1, NOW(), NOW()),
(60002, 5001, 5001, 1, NOW(), NOW()),
(60003, 5001, 10001, 1, NOW(), NOW()),
(60004, 5002, 7001, 1, NOW(), NOW()),
(60005, 5002, 7003, 1, NOW(), NOW()),
(60006, 5002, 7002, 1, NOW(), NOW()),
(60007, 5002, 7006, 1, NOW(), NOW()),
(60008, 5002, 10002, 2, NOW(), NOW()),
(60009, 5003, 3002, 1, NOW(), NOW()),
(60010, 5003, 5001, 1, NOW(), NOW()),
(60011, 5003, 9001, 1, NOW(), NOW()),
(60012, 5004, 4001, 1, NOW(), NOW()),
(60013, 5004, 4003, 1, NOW(), NOW()),
(60014, 5004, 1003, 1, NOW(), NOW()),
(60015, 5004, 5001, 1, NOW(), NOW()),
(60016, 5004, 6004, 1, NOW(), NOW()),
(60017, 5004, 8002, 1, NOW(), NOW()),
(60018, 5005, 2001, 1, NOW(), NOW()),
(60019, 5005, 2003, 1, NOW(), NOW()),
(60020, 5005, 5003, 1, NOW(), NOW()),
(60021, 5005, 8002, 2, NOW(), NOW()),
(60022, 5006, 1001, 1, NOW(), NOW()),
(60023, 5006, 6001, 1, NOW(), NOW()),
(60024, 5006, 7001, 2, NOW(), NOW()),
(60025, 5006, 5001, 2, NOW(), NOW()),
(60026, 5006, 10002, 4, NOW(), NOW()),
(60027, 5007, 3002, 1, NOW(), NOW()),
(60028, 5007, 5001, 1, NOW(), NOW()),
(60029, 5007, 10003, 1, NOW(), NOW())
ON DUPLICATE KEY UPDATE
combo_id = VALUES(combo_id),
dish_id = VALUES(dish_id),
quantity = VALUES(quantity),
updated_at = NOW();
