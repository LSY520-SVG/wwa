-- =============================================
-- 粤味轩 · 粤菜小店 初始数据
-- =============================================
USE food;

-- ---------- 门店信息 ----------
INSERT INTO store (id, name, address, phone, open_hours, status, created_at, updated_at) VALUES
(1001, '粤味轩·总店', '广州市天河区体育西路 128 号首层', '020-88886666', '10:00-22:00', 'ACTIVE', NOW(), NOW()),
(1002, '粤味轩·海珠分店', '广州市海珠区新港中路 356 号首层', '020-86668888', '10:00-22:00', 'ACTIVE', NOW(), NOW());

-- ---------- 菜品分类 ----------
INSERT INTO category (id, name, sort_order, status, created_at, updated_at) VALUES
(1, '招牌菜',  1,  'ACTIVE', NOW(), NOW()),
(2, '烧腊类',  2,  'ACTIVE', NOW(), NOW()),
(3, '煲仔菜',  3,  'ACTIVE', NOW(), NOW()),
(4, '海鲜类',  4,  'ACTIVE', NOW(), NOW()),
(5, '靓汤',    5,  'ACTIVE', NOW(), NOW()),
(6, '小炒',    6,  'ACTIVE', NOW(), NOW()),
(7, '点心',    7,  'ACTIVE', NOW(), NOW()),
(8, '主食',    8,  'ACTIVE', NOW(), NOW()),
(9, '甜品',    9,  'ACTIVE', NOW(), NOW()),
(10,'饮品',    10, 'ACTIVE', NOW(), NOW());

-- ---------- 菜品 ----------
-- ===== 招牌菜 =====
INSERT INTO dish (id, name, category_id, flavor, unit, price, stock, sold_count, discount, image_url, description, recommend_flag, sort_order, status, created_at, updated_at) VALUES
(1001, '白切鸡',        1, '咸鲜', '份', 68.00,  999, 1520, 1.00, '/uploads/dishes/baiqieji.jpg',
 '精选清远走地鸡，皮爽肉滑骨香，蘸沙姜酱油，原汁原味品尝鸡肉本真鲜甜。粤菜经典中的经典。', 1, 1, 'ON_SALE', NOW(), NOW()),

(1002, '脆皮烧鹅',      1, '咸香', '份', 88.00,  999, 1280, 1.00, '/uploads/dishes/shaoe.jpg',
 '炭火明炉烧制，皮脆如饼干，肉质鲜嫩多汁，配以酸梅酱，肥而不腻，入口即化。', 1, 2, 'ON_SALE', NOW(), NOW()),

(1003, '清蒸石斑鱼',    1, '清淡', '条', 168.00, 50,  680,  1.00, '/uploads/dishes/zhengyu.jpg',
 '鲜活东星斑现杀现蒸，豉油、姜丝、葱花提味，鱼肉洁白细嫩，尽显食材本味。', 1, 3, 'ON_SALE', NOW(), NOW()),

-- ===== 烧腊类 =====
(2001, '蜜汁叉烧',      2, '甜咸', '份', 58.00,  999, 960,  1.00, '/uploads/dishes/chasao.jpg',
 '选用梅花肉，秘制蜜汁腌制后高温烤制，色泽红亮，肉质松软，甜香四溢。', 1, 1, 'ON_SALE', NOW(), NOW()),

(2002, '烧鸭',          2, '咸香', '半只', 78.00, 200, 720,  1.00, '/uploads/dishes/shaoya.jpg',
 '整鸭腌制后炭火慢烤，皮脆肉嫩，油脂丰盈，佐以卤汁更添风味。', 0, 2, 'ON_SALE', NOW(), NOW()),

(2003, '脆皮烧肉',      2, '咸香', '份', 52.00,  999, 850,  1.00, '/uploads/dishes/shaorou.jpg',
 '五花肉烤至表皮酥脆如玻璃，肥瘦相间，蘸芥末酱油，一口下去咔嚓作响。', 0, 3, 'ON_SALE', NOW(), NOW()),

(2004, '叉烧拼烧肉',    2, '咸甜', '份', 68.00,  999, 530,  1.00, '/uploads/dishes/shuangpin.jpg',
 '招牌叉烧与脆皮烧肉双拼，一盘尝尽两种经典烧腊风味，性价比之选。', 0, 4, 'ON_SALE', NOW(), NOW()),

-- ===== 煲仔菜 =====
(3001, '腊味煲仔饭',    3, '咸香', '煲', 42.00,  999, 1100, 1.00, '/uploads/dishes/lawei_bozaifan.jpg',
 '腊肠、腊肉铺于丝苗米上，砂锅文火焖煮，锅巴金黄酥脆，淋上秘制酱油，满屋飘香。', 1, 1, 'ON_SALE', NOW(), NOW()),

(3002, '滑鸡煲仔饭',    3, '咸鲜', '煲', 38.00,  999, 890,  1.00, '/uploads/dishes/huaji_bozaifan.jpg',
 '嫩滑鸡肉与香菇铺面，米饭吸饱鸡汁精华，底部锅巴香脆，简单却极致的美味。', 0, 2, 'ON_SALE', NOW(), NOW()),

(3003, '啫啫鸡煲',      3, '咸鲜', '煲', 68.00,  200, 650,  1.00, '/uploads/dishes/zhezhe_ji.jpg',
 '鸡块大火爆炒后入砂锅焖制，上桌时滋滋作响，酱汁浓郁，姜葱香气扑鼻。', 0, 3, 'ON_SALE', NOW(), NOW()),

(3004, '羊腩煲',        3, '浓香', '煲', 78.00,  150, 420,  1.00, '/uploads/dishes/yangnanbao.jpg',
 '羊腩与马蹄、竹蔗同煲，汤汁醇厚，羊肉软烂入味，冬日暖身首选。', 0, 4, 'ON_SALE', NOW(), NOW()),

-- ===== 海鲜类 =====
(4001, '蒜蓉蒸扇贝',    4, '蒜香', '份(6只)', 58.00, 300, 780, 1.00, '/uploads/dishes/zhengshanbei.jpg',
 '新鲜扇贝配蒜蓉粉丝蒸制，蒜香与海鲜完美融合，鲜嫩弹牙。', 0, 1, 'ON_SALE', NOW(), NOW()),

(4002, '姜葱炒蟹',      4, '咸鲜', '份', 128.00, 100, 460, 1.00, '/uploads/dishes/chaoxie.jpg',
 '时令肉蟹大火爆炒，姜葱锁住蟹汁鲜甜，蟹膏饱满，回味无穷。', 1, 2, 'ON_SALE', NOW(), NOW()),

(4003, '白灼虾',        4, '清淡', '份', 88.00,  200, 920, 1.00, '/uploads/dishes/baizhuoxia.jpg',
 '鲜活基围虾白灼，保留虾的原始鲜甜，蘸酱油芥末，简约而不简单。', 0, 3, 'ON_SALE', NOW(), NOW()),

(4004, '椒盐濑尿虾',    4, '椒盐', '份', 98.00,  150, 580, 1.00, '/uploads/dishes/jiaoyan_lnx.jpg',
 '濑尿虾炸至金黄酥脆，椒盐调味，外酥里嫩，一口一个停不下来。', 0, 4, 'ON_SALE', NOW(), NOW()),

-- ===== 靓汤 =====
(5001, '老火靓汤（例汤）', 5, '清甜', '盅', 28.00, 999, 1800, 1.00, '/uploads/dishes/laohuo_tang.jpg',
 '每日精选时令食材，慢火煲足三小时，汤色清澈，滋补养生，广东人的餐桌必备。', 1, 1, 'ON_SALE', NOW(), NOW()),

(5002, '花胶鸡汤',      5, '清甜', '盅', 58.00,  200, 520, 1.00, '/uploads/dishes/huajiao_jitang.jpg',
 '花胶与走地鸡同炖，汤汁浓醇，胶质丰富，美容滋补，女士最爱。', 0, 2, 'ON_SALE', NOW(), NOW()),

(5003, '西洋菜猪骨汤',  5, '清甜', '盅', 32.00,  999, 680, 1.00, '/uploads/dishes/xiyangcai_tang.jpg',
 '西洋菜与猪筒骨慢火熬制，清润去燥，回甘悠长，老少皆宜。', 0, 3, 'ON_SALE', NOW(), NOW()),

-- ===== 小炒 =====
(6001, '干炒牛河',      6, '咸鲜', '份', 38.00,  999, 1350, 1.00, '/uploads/dishes/gancha_niuhe.jpg',
 '河粉与嫩牛肉大火快炒，镬气十足，河粉根根分明，牛肉鲜嫩，粤菜小炒之王。', 1, 1, 'ON_SALE', NOW(), NOW()),

(6002, '菜心炒牛肉',    6, '咸鲜', '份', 48.00,  999, 620, 1.00, '/uploads/dishes/caixin_niurou.jpg',
 '翠绿菜心搭配滑嫩牛肉片，大火爆炒保留蔬菜清脆，荤素搭配营养均衡。', 0, 2, 'ON_SALE', NOW(), NOW()),

(6003, '咕噜肉',        6, '酸甜', '份', 42.00,  999, 780, 1.00, '/uploads/dishes/gulurou.jpg',
 '里脊肉裹浆炸至金黄，配菠萝、彩椒翻炒，酸甜开胃，外酥里嫩，老少通吃。', 0, 3, 'ON_SALE', NOW(), NOW()),

(6004, '蒜蓉炒菜心',    6, '蒜香', '份', 22.00,  999, 950, 1.00, '/uploads/dishes/chao_caixin.jpg',
 '新鲜菜心大火快炒，蒜蓉调味，翠绿爽口，清淡解腻的佐餐良伴。', 0, 4, 'ON_SALE', NOW(), NOW()),

(6005, '豉汁炒凉瓜',    6, '微苦', '份', 28.00,  999, 380, 1.00, '/uploads/dishes/chao_liangua.jpg',
 '凉瓜切片配豆豉酱炒制，清热降火，苦尽甘来，夏日养生首选。', 0, 5, 'ON_SALE', NOW(), NOW()),

-- ===== 点心 =====
(7001, '虾饺皇',        7, '鲜咸', '笼(4只)', 32.00, 999, 1600, 1.00, '/uploads/dishes/xiajiao.jpg',
 '晶莹剔透的水晶皮包裹整只鲜虾，一口爆汁，弹牙鲜甜，粤式早茶的灵魂。', 1, 1, 'ON_SALE', NOW(), NOW()),

(7002, '叉烧包',        7, '甜咸', '笼(3只)', 22.00, 999, 1200, 1.00, '/uploads/dishes/chasaobao.jpg',
 '松软发面包裹蜜汁叉烧馅，开口笑造型，甜咸交织，经典粤式面点。', 0, 2, 'ON_SALE', NOW(), NOW()),

(7003, '鲜虾烧卖',      7, '鲜咸', '笼(4只)', 28.00, 999, 1100, 1.00, '/uploads/dishes/shaomai.jpg',
 '猪肉虾仁双拼馅料，顶部缀以蟹籽点缀，鲜香满口，茶楼必点。', 1, 3, 'ON_SALE', NOW(), NOW()),

(7004, '肠粉',          7, '清淡', '份', 22.00,  999, 1400, 1.00, '/uploads/dishes/changfen.jpg',
 '米浆蒸制的薄如蝉翼肠粉皮，包裹鲜虾或叉烧，淋上特调酱油，滑嫩爽口。', 1, 4, 'ON_SALE', NOW(), NOW()),

(7005, '凤爪',          7, '咸鲜', '份', 25.00,  999, 820, 1.00, '/uploads/dishes/fengzhua.jpg',
 '先炸后蒸的豉汁凤爪，入口即化，骨肉分离，满满胶原蛋白。', 0, 5, 'ON_SALE', NOW(), NOW()),

(7006, '蛋挞',          7, '甜香', '份(3只)', 18.00, 999, 1050, 1.00, '/uploads/dishes/danta.jpg',
 '酥脆挞皮搭配嫩滑蛋奶馅，微焦表面带有焦糖香气，甜而不腻。', 0, 6, 'ON_SALE', NOW(), NOW()),

(7007, '流沙包',        7, '甜咸', '笼(3只)', 26.00, 999, 780, 1.00, '/uploads/dishes/liushabao.jpg',
 '掰开瞬间金黄奶黄馅缓缓流出，咸蛋黄的咸香与奶油的甜腻完美结合。', 0, 7, 'ON_SALE', NOW(), NOW()),

-- ===== 主食 =====
(8001, '鲍汁捞面',      8, '鲜香', '份', 38.00,  999, 480, 1.00, '/uploads/dishes/baozhi_laomian.jpg',
 '弹牙竹升面配浓郁鲍汁，拌匀后面条挂满酱汁，鲜美满分。', 0, 1, 'ON_SALE', NOW(), NOW()),

(8002, '虾仁炒饭',      8, '咸鲜', '份', 32.00,  999, 720, 1.00, '/uploads/dishes/xiaren_chaofan.jpg',
 '粒粒分明的蛋炒饭配饱满虾仁，镬气十足，简单却满足。', 0, 2, 'ON_SALE', NOW(), NOW()),

(8003, '生滚鱼片粥',    8, '清鲜', '碗', 28.00,  999, 560, 1.00, '/uploads/dishes/yupian_zhou.jpg',
 '绵密白粥配鲜切鱼片，鱼片入粥即熟，嫩滑鲜甜，暖胃舒心。', 0, 3, 'ON_SALE', NOW(), NOW()),

(8004, '艇仔粥',        8, '鲜香', '碗', 25.00,  999, 430, 1.00, '/uploads/dishes/tingzai_zhou.jpg',
 '传统广州名粥，鱼片、叉烧、花生、油条碎等丰富配料，料足味鲜。', 0, 4, 'ON_SALE', NOW(), NOW()),

-- ===== 甜品 =====
(9001, '双皮奶',        9, '甜香', '碗', 18.00,  999, 1100, 1.00, '/uploads/dishes/shuangpinai.jpg',
 '顺德传统甜品，水牛奶两次成皮，口感嫩滑如丝，奶香浓郁，冷热皆宜。', 1, 1, 'ON_SALE', NOW(), NOW()),

(9002, '杨枝甘露',      9, '清甜', '杯', 22.00,  999, 880, 1.00, '/uploads/dishes/yangzhi_ganlu.jpg',
 '芒果、西柚粒、椰浆与西米的经典组合，清新解腻，饭后甜蜜首选。', 1, 2, 'ON_SALE', NOW(), NOW()),

(9003, '姜撞奶',        9, '甜辣', '碗', 16.00,  999, 620, 1.00, '/uploads/dishes/jiangzhuangnai.jpg',
 '姜汁与热牛奶碰撞凝结，口感似布丁般嫩滑，微辣回甘，驱寒暖胃。', 0, 3, 'ON_SALE', NOW(), NOW()),

(9004, '红豆沙',        9, '清甜', '碗', 15.00,  999, 480, 1.00, '/uploads/dishes/hongdousha.jpg',
 '红豆慢熬至绵密起沙，加入陈皮提香，甜而不腻，传统广式糖水。', 0, 4, 'ON_SALE', NOW(), NOW()),

-- ===== 饮品 =====
(10001, '冻柠茶',       10, '酸甜', '杯', 12.00, 999, 1500, 1.00, '/uploads/dishes/dongningcha.jpg',
 '新鲜柠檬片配锡兰红茶，冰爽解渴，酸甜平衡，港粤茶餐厅标配。', 0, 1, 'ON_SALE', NOW(), NOW()),

(10002, '丝袜奶茶',     10, '醇厚', '杯', 15.00, 999, 1200, 1.00, '/uploads/dishes/siwa_naicha.jpg',
 '多次撞茶工艺，茶味浓郁顺滑，奶香与茶香交融，正宗港式味道。', 1, 2, 'ON_SALE', NOW(), NOW()),

(10003, '凉茶',         10, '微苦', '杯', 10.00, 999, 680, 1.00, '/uploads/dishes/liangcha.jpg',
 '传统广式凉茶，清热去火，微苦回甘，岭南人祛湿降火的日常饮品。', 0, 3, 'ON_SALE', NOW(), NOW()),

(10004, '鲜榨甘蔗汁',   10, '清甜', '杯', 16.00, 999, 520, 1.00, '/uploads/dishes/ganzhe_zhi.jpg',
 '新鲜甘蔗现榨，清甜润喉，不添加任何糖分，天然解渴好选择。', 0, 4, 'ON_SALE', NOW(), NOW());

-- ---------- 套餐 ----------
INSERT INTO combo (id, name, price, stock, image_url, description, status, created_at, updated_at) VALUES
(5001, '烧腊双拼饭套餐',   45.00, 999, '/uploads/dishes/combo_shaola.jpg',
 '叉烧拼烧肉 + 米饭 + 例汤 + 冻柠茶，经典烧腊一人食，实惠饱腹。', 'ON_SALE', NOW(), NOW()),

(5002, '粤式点心下午茶套餐', 68.00, 999, '/uploads/dishes/combo_dimsum.jpg',
 '虾饺皇 + 鲜虾烧卖 + 叉烧包 + 蛋挞 + 丝袜奶茶，五款精选点心配港式奶茶，三五好友叹下午茶。', 'ON_SALE', NOW(), NOW()),

(5003, '煲仔饭暖心套餐',   58.00, 999, '/uploads/dishes/combo_bozai.jpg',
 '腊味煲仔饭 + 老火靓汤 + 双皮奶，一煲饭一盅汤一碗甜品，滋味暖心。', 'ON_SALE', NOW(), NOW()),

(5004, '海鲜盛宴（2-3人）', 298.00, 100, '/uploads/dishes/combo_seafood.jpg',
 '蒜蓉蒸扇贝 + 白灼虾 + 清蒸石斑鱼 + 老火靓汤 + 蒜蓉炒菜心 + 虾仁炒饭，海鲜控的终极满足。', 'ON_SALE', NOW(), NOW());

-- ---------- 套餐明细 ----------
INSERT INTO combo_item (id, combo_id, dish_id, quantity, created_at, updated_at) VALUES
-- 烧腊双拼饭套餐
(60001, 5001, 2004, 1, NOW(), NOW()),   -- 叉烧拼烧肉
(60002, 5001, 5001, 1, NOW(), NOW()),   -- 老火靓汤
(60003, 5001, 10001, 1, NOW(), NOW()),  -- 冻柠茶

-- 粤式点心下午茶套餐
(60004, 5002, 7001, 1, NOW(), NOW()),   -- 虾饺皇
(60005, 5002, 7003, 1, NOW(), NOW()),   -- 鲜虾烧卖
(60006, 5002, 7002, 1, NOW(), NOW()),   -- 叉烧包
(60007, 5002, 7006, 1, NOW(), NOW()),   -- 蛋挞
(60008, 5002, 10002, 1, NOW(), NOW()),  -- 丝袜奶茶

-- 煲仔饭暖心套餐
(60009, 5003, 3001, 1, NOW(), NOW()),   -- 腊味煲仔饭
(60010, 5003, 5001, 1, NOW(), NOW()),   -- 老火靓汤
(60011, 5003, 9001, 1, NOW(), NOW()),   -- 双皮奶

-- 海鲜盛宴
(60012, 5004, 4001, 1, NOW(), NOW()),   -- 蒜蓉蒸扇贝
(60013, 5004, 4003, 1, NOW(), NOW()),   -- 白灼虾
(60014, 5004, 1003, 1, NOW(), NOW()),   -- 清蒸石斑鱼
(60015, 5004, 5001, 1, NOW(), NOW()),   -- 老火靓汤
(60016, 5004, 6004, 1, NOW(), NOW()),   -- 蒜蓉炒菜心
(60017, 5004, 8002, 1, NOW(), NOW());   -- 虾仁炒饭

-- ---------- 内容（首页轮播/公告） ----------
INSERT INTO content (id, type, title, image_url, content, sort_order, status, created_at, updated_at) VALUES
(8001, 'BANNER', '新店开业，全场八折', '/uploads/dishes/combo_dimsum.jpg',
 '粤味轩盛大开业！即日起至本月底，全场菜品享八折优惠，点心买三笼送一笼！', 1, 'ACTIVE', NOW(), NOW()),

(8002, 'BANNER', '招牌烧腊，限时特惠', '/uploads/dishes/chasao.jpg',
 '每日限量供应明炉烧鹅、蜜汁叉烧，下午茶时段点心套餐立减 10 元。', 2, 'ACTIVE', NOW(), NOW()),

(8003, 'NOTICE', '营业时间调整通知', NULL,
 '亲爱的顾客，本店营业时间调整为每日 10:00-22:00，午市 11:00-14:00 供应煲仔饭，敬请留意。', 1, 'ACTIVE', NOW(), NOW());

-- ---------- 管理员账号（密码: admin123） ----------
INSERT INTO users (id, username, password_hash, role, nickname, status, created_at, updated_at) VALUES
(1, 'admin', '$2a$10$4aMbyGCFk7OkVIDi6/q6Le12VpQ/NTfBgwTXBg3Im8E1SLHqTdwc6', 'ADMIN', '管理员', 'ACTIVE', NOW(), NOW());


-- ---------- ?????????? ----------
ALTER TABLE combo ADD COLUMN IF NOT EXISTS combo_type VARCHAR(30) NOT NULL DEFAULT '???';
ALTER TABLE combo ADD COLUMN IF NOT EXISTS person_count INT NOT NULL DEFAULT 1;
ALTER TABLE combo ADD COLUMN IF NOT EXISTS original_price DECIMAL(10,2) NULL;
ALTER TABLE combo ADD COLUMN IF NOT EXISTS sold_count INT NOT NULL DEFAULT 0;

INSERT INTO combo (id, name, combo_type, person_count, price, original_price, stock, sold_count, image_url, description, status, created_at, updated_at) VALUES
(5001, '???????', '???', 1, 45.00, 56.00, 999, 428, '/uploads/dishes/combo_shaola.jpg', '????? + ?? + ?? + ?????????????????', 'ON_SALE', NOW(), NOW()),
(5002, '???????', '???', 2, 68.00, 88.00, 999, 236, '/uploads/dishes/combo_dimsum.jpg', '??? + ???? + ??? + ?? + ?????????????', 'ON_SALE', NOW(), NOW()),
(5003, '???????', '???', 1, 58.00, 72.00, 999, 312, '/uploads/dishes/combo_bozai.jpg', '????? + ???? + ????????????????????', 'ON_SALE', NOW(), NOW()),
(5004, '??????', '???', 4, 298.00, 368.00, 120, 186, '/uploads/dishes/combo_seafood.jpg', '????? + ??? + ????? + ???? + ???? + ????????????', 'ON_SALE', NOW(), NOW()),
(5005, '??????', '???', 2, 128.00, 156.00, 220, 165, '/uploads/dishes/combo_shaola.jpg', '???????????????????????????', 'ON_SALE', NOW(), NOW()),
(5006, '??????', '???', 4, 238.00, 288.00, 160, 132, '/uploads/dishes/combo_seafood.jpg', '????????????????????????????????', 'ON_SALE', NOW(), NOW()),
(5007, '???????', '???', 1, 39.00, 49.00, 320, 268, '/uploads/dishes/combo_bozai.jpg', '?????????????????????????????', 'ON_SALE', NOW(), NOW())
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
(60009, 5003, 3001, 1, NOW(), NOW()),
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
