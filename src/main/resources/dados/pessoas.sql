-- Frente 3 · as 6 pessoas. O e-mail é único na tabela.
-- Roda a cada subida: o ON CONFLICT pula a pessoa cujo e-mail já está lá.
INSERT INTO pessoa (nome, email, area, senioridade) VALUES
  ('Ana Nogueira', 'ana@exemplo.com', 'Front-end', 'Júnior'),
  ('Bruno Sales', 'bruno@exemplo.com', 'Back-end', 'Júnior'),
  ('Carla Menezes', 'carla@exemplo.com', 'Dados', 'Estágio'),
  ('Diego Tavares', 'diego@exemplo.com', 'Front-end', 'Pleno'),
  ('Elisa Prado', 'elisa@exemplo.com', 'Mobile', 'Júnior'),
  ('Fábio Vasconcelos', 'fabio@exemplo.com', 'Back-end', 'Pleno')
ON CONFLICT (email) DO NOTHING;
