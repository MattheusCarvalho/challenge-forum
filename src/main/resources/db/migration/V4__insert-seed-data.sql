-- Usuário de teste: login=admin@forumhub.com senha=123456 (bcrypt)
INSERT INTO usuarios (nome, email, senha)
VALUES ('Admin ForumHub', 'admin@forumhub.com', '$2a$10$Y7qU0FfME4FgvNLQ2NRQT.K7vG8HbOIJz5qZ3eW1kXmBZpHJCe5a');

-- Cursos iniciais
INSERT INTO cursos (nome, categoria) VALUES ('Java', 'Programação');
INSERT INTO cursos (nome, categoria) VALUES ('Spring Boot', 'Programação');
INSERT INTO cursos (nome, categoria) VALUES ('Python', 'Programação');
