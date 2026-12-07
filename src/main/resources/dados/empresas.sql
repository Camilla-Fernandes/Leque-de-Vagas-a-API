-- Frente 2 · as 5 empresas. Sem a coluna id: quem numera é o banco.
-- Roda a cada subida: o ON CONFLICT pula a empresa cujo slug já está lá.
-- Roda ANTES de vagas.sql: cada vaga procura o id da empresa pelo slug.
INSERT INTO empresa (nome, slug, site, descricao) VALUES
  ('Aurora Tech', 'aurora-tech', 'aurora.tech', 'Produto de gestão para clínicas. Time pequeno, remoto desde 2020.'),
  ('Nuvem Rosa', 'nuvem-rosa', 'nuvemrosa.com.br', 'Consultoria de dados para o varejo do Nordeste.'),
  ('Mareh Digital', 'mareh-digital', 'mareh.digital', 'Agência de produtos digitais em Olinda.'),
  ('Coral Labs', 'coral-labs', 'corallabs.io', 'Plataforma de educação corporativa.'),
  ('Tucano Systems', 'tucano-systems', 'tucano.sys.br', 'Integrações e APIs para logística.')
ON CONFLICT (slug) DO NOTHING;
