-- Nonce一次性取出并删除
-- KEYS[1] nonce key
-- GET + DEL 在 Redis 内一次完成, 并发下同一 nonce 只会被一方消费成功(其余返回 nil)
local value = redis.call('GET', KEYS[1])
if value then
    redis.call('DEL', KEYS[1])
end
return value
