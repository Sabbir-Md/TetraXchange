-- The Java service calls this while holding the auction's MySQL row lock.
-- KEYS[1] is the Redis participant set.
-- ARGV contains the joining user ID, capacity, and committed participant IDs.

local key = KEYS[1]
local userId = ARGV[1]
local capacity = tonumber(ARGV[2])

if not capacity or capacity < 5 or capacity > 10
        or capacity ~= math.floor(capacity) then
    return redis.error_reply('invalid auction capacity')
end

redis.call('DEL', key)
for i = 3, #ARGV do
    redis.call('SADD', key, ARGV[i])
end
redis.call('EXPIRE', key, 3600)

if redis.call('SISMEMBER', key, userId) == 1 then
    return 2 -- Already joined
end

if redis.call('SCARD', key) >= capacity then
    return 0 -- Auction is full
end

redis.call('SADD', key, userId)
redis.call('EXPIRE', key, 3600)
return 1 -- Seat accepted for the SQL transaction to commit