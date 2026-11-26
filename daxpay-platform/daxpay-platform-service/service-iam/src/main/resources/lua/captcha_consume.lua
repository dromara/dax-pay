-- 图形验证码一次性取出并删除
-- KEYS[1] 验证码key
-- GET + DEL 在 Redis 内一次完成, 并发下同一验证码只会被一方取到(其余返回 nil)
local code = redis.call('GET', KEYS[1])
if code then
    redis.call('DEL', KEYS[1])
end
return code
