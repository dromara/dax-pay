-- 验证码错误计数原子脚本(短信/邮箱验证码共用)
-- KEYS[1] 验证码上下文key; KEYS[2] 失败计数key; ARGV[1] TTL秒
-- 返回自增后的失败次数; 上下文已不存在(过期/已作废/已消费)时返回 -1 且不计数
if redis.call('EXISTS', KEYS[1]) == 0 then
    return -1
end
local current = redis.call('INCR', KEYS[2])
redis.call('EXPIRE', KEYS[2], ARGV[1])
return current
