INSERT INTO `user` (username, email, password) VALUES 
('admin', 'admin@gym.com', 'admin123')
ON DUPLICATE KEY UPDATE username=username;

INSERT INTO coach (coachid, name, address, gender, phone, status, picture) VALUES
('CID-1', 'John Doe', '123 Fitness St', 'Male', '1234567890', 'Active', ''),
('CID-2', 'Jane Smith', '456 Muscle Ave', 'Female', '0987654321', 'Active', '')
ON DUPLICATE KEY UPDATE name=name;

INSERT INTO member (email, memberid, name, address, phone, gender, schedule, startDate, endDate, price, status, picture) VALUES
('member1@gym.com', 'MID-1', 'Alice Brown', '789 Workout Rd', '5551234567', 'Female', 'Morning', '2026-01-01', '2026-02-01', 50.0, 'Paid', ''),
('member2@gym.com', 'MID-2', 'Bob White', '321 Health Blvd', '5559876543', 'Male', 'Evening', '2026-01-15', '2026-02-15', 50.0, 'Due', '')
ON DUPLICATE KEY UPDATE name=name;
