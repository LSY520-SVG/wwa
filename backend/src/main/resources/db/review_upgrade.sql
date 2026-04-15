USE food;

ALTER TABLE review
  ADD COLUMN IF NOT EXISTS item_type VARCHAR(20) NOT NULL DEFAULT 'DISH' AFTER order_id,
  MODIFY COLUMN rating DECIMAL(2,1) NOT NULL,
  ADD COLUMN IF NOT EXISTS reply_content TEXT AFTER image_urls,
  ADD COLUMN IF NOT EXISTS reply_image_urls TEXT AFTER reply_content,
  ADD COLUMN IF NOT EXISTS reply_at DATETIME AFTER reply_image_urls;

UPDATE review
SET item_type = 'DISH'
WHERE item_type IS NULL OR item_type = '';
