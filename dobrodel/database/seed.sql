-- Synthetic data for an isolated local database.
INSERT INTO categories (name, description) VALUES ('Тестовая категория', 'Данные локальной проверки')
ON CONFLICT (name) DO NOTHING;
INSERT INTO tags (name) VALUES ('Демонстрация') ON CONFLICT (name) DO NOTHING;

INSERT INTO users (name, surname, email, phone, birth_date, password, role)
VALUES ('Тест', 'Организатор', 'organizer@example.test', '+12025550199', DATE '2000-01-01',
        crypt(encode(gen_random_bytes(18), 'hex'), gen_salt('bf')), 'ОРГАНИЗАТОР')
ON CONFLICT (email) DO NOTHING;

INSERT INTO organizations (name, description, contact_email, documents, status, created_by)
SELECT 'Тестовая организация', 'Синтетическая запись', 'organization@example.test',
       ARRAY[]::text[], 'ПОДТВЕРЖДЕНА', users.id
FROM users WHERE users.email = 'organizer@example.test'
ON CONFLICT (contact_email) DO NOTHING;

INSERT INTO locations (address, geom)
SELECT 'Синтетическая точка', ST_SetSRID(ST_MakePoint(0, 0), 4326)
WHERE NOT EXISTS (SELECT 1 FROM locations WHERE address = 'Синтетическая точка');

INSERT INTO projects (title, description, category_id, location_id, start_date, end_date,
                      status, organizer_id, organization_id, min_age, max_participants, image_url)
SELECT 'Тестовый волонтёрский проект', 'Синтетические данные для локальной проверки',
       categories.id, locations.id, CURRENT_TIMESTAMP + INTERVAL '1 month',
       CURRENT_TIMESTAMP + INTERVAL '1 month 2 hours', 'ОЖИДАЕТСЯ', users.id, organizations.id, 14, 10, ''
FROM categories, locations, users, organizations
WHERE categories.name = 'Тестовая категория'
  AND locations.address = 'Синтетическая точка'
  AND users.email = 'organizer@example.test'
  AND organizations.contact_email = 'organization@example.test'
  AND NOT EXISTS (SELECT 1 FROM projects WHERE title = 'Тестовый волонтёрский проект');

INSERT INTO project_tags (project_id, tag_id)
SELECT projects.id, tags.id
FROM projects, tags
WHERE projects.title = 'Тестовый волонтёрский проект' AND tags.name = 'Демонстрация'
ON CONFLICT DO NOTHING;
