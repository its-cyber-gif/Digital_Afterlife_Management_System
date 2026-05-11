SELECT *
FROM NOMINEE;


SELECT *
FROM USER
WHERE status = 'Active';


SELECT *
FROM DIGITAL_ASSET
ORDER BY unlock_delay_days;


SELECT user_id, COUNT(asset_id) AS total_assets
FROM DIGITAL_ASSET
GROUP BY user_id;


SELECT u.name, d.asset_type, d.provider_name
FROM USER u
JOIN DIGITAL_ASSET d
ON u.user_id = d.user_id;


SELECT *
FROM NOMINEE
WHERE relationship = 'wife';


SELECT u.name, d.asset_type, d.provider_name,d.file
FROM USER as u
JOIN DIGITAL_ASSET as d
ON u.user_id = d.user_id;


SELECT u.name, d.verification_status
FROM USER u
JOIN DEATH_VERIFICATION d
ON u.user_id = d.user_id
WHERE d.verification_status = 'verified';



SELECT u.name AS user_name, n.name AS nominee_name, n.relationship
FROM USER u
JOIN NOMINEE n
ON u.user_id = n.user_id;



SELECT name
FROM USER
WHERE user_id IN (
SELECT user_id
FROM DIGITAL_ASSET
);


SELECT name
FROM NOMINEE
WHERE nominee_id IN (
SELECT nominee_id
FROM ACCESS_REQUEST
);


SELECT user_id, COUNT(asset_id) AS total_assets
FROM DIGITAL_ASSET
GROUP BY user_id
HAVING COUNT(asset_id) = (
SELECT MAX(asset_count)
FROM (
SELECT COUNT(asset_id) AS asset_count
FROM DIGITAL_ASSET
GROUP BY user_id
) AS temp
);



SELECT user_id,
COUNT(asset_id) AS total_assets,
RANK() OVER (ORDER BY COUNT(asset_id) DESC) AS asset_rank
FROM DIGITAL_ASSET
GROUP BY user_id;


SELECT d.asset_type,
COUNT(a.request_id) AS total_requests
FROM DIGITAL_ASSET d
LEFT JOIN ACCESS_REQUEST a
ON d.asset_id = a.asset_id
GROUP BY d.asset_type;



SELECT DISTINCT u.name
FROM USER u
JOIN DIGITAL_ASSET d ON u.user_id = d.user_id
WHERE d.asset_id IN (
SELECT asset_id
FROM ACCESS_REQUEST
);


