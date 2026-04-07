
TRUNCATE TABLE client_services CASCADE;
TRUNCATE TABLE clients CASCADE;
TRUNCATE TABLE trainers CASCADE;
TRUNCATE TABLE lockers CASCADE;
TRUNCATE TABLE additional_services CASCADE;


INSERT INTO trainers (surname, name, patronymic, phone, email, specialization, experience_years, hourly_rate, status, is_active, created_at, updated_at) VALUES
('Иванов', 'Алексей', 'Сергеевич', '+79161234567', 'ivanov@skillfitbox.ru', 'Бодибилдинг, силовые тренировки', 8, 1500.00, 'WORKING', true, NOW(), NOW()),
('Петрова', 'Мария', 'Ивановна', '+79169876543', 'petrova@skillfitbox.ru', 'Йога, пилатес, стретчинг', 6, 1200.00, 'WORKING', true, NOW(), NOW()),
('Сидоров', 'Дмитрий', 'Владимирович', '+79167778899', 'sidorov@skillfitbox.ru', 'Кроссфит, функциональный тренинг', 5, 1300.00, 'WORKING', true, NOW(), NOW()),
('Козлова', 'Анна', 'Петровна', '+79165554433', 'kozlova@skillfitbox.ru', 'Кардио-тренировки, похудение', 7, 1100.00, 'VACATION', true, NOW(), NOW()),
('Николаев', 'Сергей', 'Андреевич', '+79163332211', 'nikolaev@skillfitbox.ru', 'Реабилитация, ЛФК', 10, 1700.00, 'WORKING', true, NOW(), NOW()),
('Федорова', 'Екатерина', 'Дмитриевна', '+79162223344', 'fedorova@skillfitbox.ru', 'Танцевальный фитнес, Zumba', 4, 1000.00, 'WORKING', true, NOW(), NOW()),
('Морозов', 'Иван', 'Алексеевич', '+79161112233', 'morozov@skillfitbox.ru', 'Бокс, единоборства', 9, 1400.00, 'FIRED', false, NOW(), NOW()),
('Васнецова', 'Ольга', 'Сергеевна', '+79164445566', 'vasnecova@skillfitbox.ru', 'Плавание, аквааэробика', 8, 1250.00, 'WORKING', true, NOW(), NOW());


INSERT INTO clients (surname, name, patronymic, birthday, phone, email, address, description, is_active, archived, trainer_id, membership_type, membership_start_date, membership_end_date, registration_date, total_visits, loyalty_points, last_visit_date, send_notifications, send_marketing, created_at, updated_at) VALUES
('Шварценеггер', 'Арнольд', 'Густавич', '1947-07-30', '+79654852154', 'arni@example.com', 'г. Москва, ул. Фитнесная, 1', 'Постоянный клиент, посещает 5 раз в неделю', true, false, 1, 'PREMIUM', '2024-01-01', '2024-12-31', '2023-01-15', 45, 450, CURRENT_DATE - 7, true, false, NOW(), NOW()),
('Стоун', 'Шэрон', 'Мари', '1958-03-10', '+79651234567', 'sharon@example.com', 'г. Москва, ул. Актерская, 15', 'Предпочитает утренние тренировки', true, false, 2, 'STANDARD', '2024-04-01', '2024-09-30', '2024-03-20', 32, 320, CURRENT_DATE - 7, true, true, NOW(), NOW()),
('Ван Дамм', 'Жан-Клод', 'Камиль', '1960-10-18', '+79652345678', 'vandamme@example.com', 'г. Москва, ул. Спортивная, 22', 'Бывший чемпион по кикбоксингу', true, false, 1, 'VIP', '2024-02-15', '2024-12-31', '2023-11-10', 28, 280, CURRENT_DATE - 7, true, false, NOW(), NOW()),
('Джоли', 'Анджелина', 'Войт', '1975-06-04', '+79653456789', 'jolie@example.com', 'г. Москва, ул. Голливудская, 7', 'Интересуется йогой и медитацией', true, false, 3, 'BASIC', '2024-07-15', '2024-08-15', '2024-06-01', 19, 190, CURRENT_DATE - 3, true, false, NOW(), NOW()),
('Питт', 'Брэд', 'Уильям', '1963-12-18', '+79654567890', 'pitt@example.com', 'г. Москва, ул. Кинозвезд, 12', 'Занимается бодибилдингом', true, false, 2, 'UNLIMITED', '2024-01-10', '2024-12-31', '2023-12-05', 37, 370, CURRENT_DATE - 3, true, true, NOW(), NOW()),
('Круз', 'Том', 'Круз Мапотер IV', '1962-07-03', '+79655678901', 'cruise@example.com', 'г. Москва, ул. Миссионерская, 3', 'Экстремальные тренировки', true, false, 1, 'PREMIUM', '2024-05-01', '2024-10-31', '2024-04-15', 41, 410, CURRENT_DATE - 3, true, false, NOW(), NOW()),
('Робертс', 'Джулия', 'Фиона', '1967-10-28', '+79656789012', 'roberts@example.com', 'г. Москва, ул. Красоты, 18', 'Предпочитает групповые занятия', true, false, 3, 'BASIC', '2024-07-01', '2024-07-31', '2024-06-20', 15, 150, CURRENT_DATE - 1, true, false, NOW(), NOW()),
('Ди Каприо', 'Леонардо', 'Вильгельм', '1974-11-11', '+79657890123', 'dicaprio@example.com', 'г. Москва, ул. Оскаровская, 5', 'Интересуется экологичными тренировками', true, false, 2, 'VIP', '2024-03-20', '2024-12-31', '2024-02-28', 29, 290, CURRENT_DATE - 1, true, true, NOW(), NOW()),
('Смит', 'Уилл', 'Кэрролл', '1968-09-25', '+79658901234', 'smith@example.com', 'г. Москва, ул. Музыкальная, 9', 'Любит сочетать музыку и тренировки', true, false, 1, 'STANDARD', '2024-07-20', '2024-08-20', '2024-07-10', 23, 230, CURRENT_DATE - 1, true, false, NOW(), NOW()),
('Джонсон', 'Дуэйн', 'Дуглас', '1972-05-02', '+79659012345', 'johnson@example.com', 'г. Москва, ул. Каменная, 21', 'Профессиональный рестлер', true, false, 3, 'UNLIMITED', '2024-02-01', '2024-12-31', '2024-01-15', 38, 380, CURRENT_DATE - 1, true, false, NOW(), NOW());


INSERT INTO lockers (locker_number, location, status, size, has_key, daily_rate, monthly_rate, created_at, updated_at) VALUES
('A001', '1 этаж, зона ресепшен', 'AVAILABLE', 'SMALL', true, 100.00, 2500.00, NOW(), NOW()),
('A002', '1 этаж, зона ресепшен', 'AVAILABLE', 'SMALL', true, 100.00, 2500.00, NOW(), NOW()),
('A003', '1 этаж, зона ресепшен', 'AVAILABLE', 'SMALL', true, 100.00, 2500.00, NOW(), NOW()),
('B001', '2 этаж, раздевалка', 'AVAILABLE', 'MEDIUM', true, 150.00, 3500.00, NOW(), NOW()),
('B002', '2 этаж, раздевалка', 'AVAILABLE', 'MEDIUM', true, 150.00, 3500.00, NOW(), NOW()),
('B003', '2 этаж, раздевалка', 'AVAILABLE', 'MEDIUM', true, 150.00, 3500.00, NOW(), NOW()),
('C001', '3 этаж, spa-зона', 'AVAILABLE', 'LARGE', true, 200.00, 5000.00, NOW(), NOW()),
('C002', '3 этаж, spa-зона', 'AVAILABLE', 'LARGE', true, 200.00, 5000.00, NOW(), NOW()),
('D001', 'Бассейн, раздевалка', 'AVAILABLE', 'SMALL', false, 80.00, 2000.00, NOW(), NOW()),
('D002', 'Бассейн, раздевалка', 'AVAILABLE', 'SMALL', false, 80.00, 2000.00, NOW(), NOW());


INSERT INTO additional_services (name, description, price, service_type, duration_type, duration_minutes, is_active, max_capacity, current_capacity, created_at, updated_at) VALUES
('Персональная тренировка', 'Индивидуальные занятия с персональным тренером', 1500.00, 'PERSONAL_TRAINING', 'MINUTES_60', 60, true, 1, 0, NOW(), NOW()),
('Массаж спортивный', 'Спортивный массаж для восстановления мышц', 2000.00, 'MASSAGE', 'MINUTES_60', 60, true, 2, 0, NOW(), NOW()),
('Массаж расслабляющий', 'Расслабляющий массаж для снятия стресса', 1800.00, 'MASSAGE', 'MINUTES_60', 60, true, 2, 0, NOW(), NOW()),
('Солярий', 'Сеанс искусственного загара', 500.00, 'OTHER', 'MINUTES_15', 15, true, 3, 0, NOW(), NOW()),
('Бассейн', 'Посещение бассейна с инструктором', 800.00, 'SWIMMING_POOL', 'HOURS_2', 120, true, 20, 0, NOW(), NOW()),
('Фитнес-бар', 'Спортивное питание и коктейли', 1200.00, 'OTHER', 'SESSION', NULL, true, 50, 0, NOW(), NOW()),
('Йога для начинающих', 'Групповые занятия йогой для новичков', 700.00, 'YOGA', 'MINUTES_60', 60, true, 15, 0, NOW(), NOW()),
('Пилатес продвинутый', 'Продвинутые занятия пилатесом', 750.00, 'PILATES', 'MINUTES_60', 60, true, 12, 0, NOW(), NOW()),
('Кроссфит групповой', 'Групповые занятия кроссфитом', 850.00, 'CROSSFIT', 'MINUTES_90', 90, true, 20, 0, NOW(), NOW()),
('Сауна финская', 'Посещение финской сауны', 600.00, 'SAUNA', 'MINUTES_30', 30, true, 10, 0, NOW(), NOW()),
('SPA-комплекс', 'Комплекс SPA-процедур', 3000.00, 'OTHER', 'MINUTES_120', 120, true, 5, 0, NOW(), NOW()),
('Консультация диетолога', 'Индивидуальная консультация по питанию', 2500.00, 'NUTRITION_CONSULTATION', 'MINUTES_60', 60, true, 1, 0, NOW(), NOW());


UPDATE lockers SET status = 'OCCUPIED', client_id = 1, rent_start_date = NOW() WHERE id = 1;
UPDATE lockers SET status = 'OCCUPIED', client_id = 2, rent_start_date = NOW() WHERE id = 2;
UPDATE lockers SET status = 'OCCUPIED', client_id = 3, rent_start_date = NOW() WHERE id = 3;
UPDATE lockers SET status = 'OCCUPIED', client_id = 4, rent_start_date = NOW() WHERE id = 4;
UPDATE lockers SET status = 'OCCUPIED', client_id = 5, rent_start_date = NOW() WHERE id = 5;
UPDATE lockers SET status = 'OCCUPIED', client_id = 6, rent_start_date = NOW() WHERE id = 6;
UPDATE lockers SET status = 'OCCUPIED', client_id = 7, rent_start_date = NOW() WHERE id = 7;
UPDATE lockers SET status = 'OCCUPIED', client_id = 8, rent_start_date = NOW() WHERE id = 8;
UPDATE lockers SET status = 'OCCUPIED', client_id = 9, rent_start_date = NOW() WHERE id = 9;
UPDATE lockers SET status = 'OCCUPIED', client_id = 10, rent_start_date = NOW() WHERE id = 10;
