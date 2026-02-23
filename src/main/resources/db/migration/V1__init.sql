CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE individuos (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  cod_sigas VARCHAR(50) NOT NULL UNIQUE,
  nome VARCHAR(255) NOT NULL,
  sexo VARCHAR(20) NOT NULL,
  data_nascimento DATE NOT NULL,
  nacao VARCHAR(100) NOT NULL DEFAULT 'Angola',
  provincia VARCHAR(150),
  municipio VARCHAR(150) NOT NULL,
  comuna VARCHAR(150),
  aldeia VARCHAR(150),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE registros (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  individuo_id UUID NOT NULL REFERENCES individuos(id),
  data_registro DATE NOT NULL,
  tipo VARCHAR(120) NOT NULL,
  status VARCHAR(120) NOT NULL,
  origem VARCHAR(40) NOT NULL DEFAULT 'UNKNOWN',
  responsavel_nome VARCHAR(255),
  responsavel_tipo VARCHAR(20),
  texto TEXT,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_registros_individuo_data ON registros(individuo_id, data_registro);

CREATE TABLE registro_situacoes (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  registro_id UUID NOT NULL REFERENCES registros(id) ON DELETE CASCADE,
  ordem INT NOT NULL,
  descricao VARCHAR(255) NOT NULL,
  area VARCHAR(120)
);

CREATE TABLE registro_acoes (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  registro_id UUID NOT NULL REFERENCES registros(id) ON DELETE CASCADE,
  ordem INT NOT NULL,
  descricao VARCHAR(255) NOT NULL,
  area VARCHAR(120)
);

CREATE TABLE registro_vulnerabilidades (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  registro_id UUID NOT NULL REFERENCES registros(id) ON DELETE CASCADE,
  vulnerabilidade VARCHAR(255) NOT NULL
);

CREATE TABLE localidades_aportes (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  provincia VARCHAR(150) NOT NULL,
  municipio VARCHAR(150) NOT NULL,
  comuna VARCHAR(150),
  aldeia VARCHAR(150)
);

CREATE INDEX idx_localidades_prov_mun_com ON localidades_aportes(provincia, municipio, comuna);

CREATE OR REPLACE FUNCTION set_updated_at() RETURNS TRIGGER AS $$
BEGIN
  NEW.updated_at = now();
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_individuos_updated_at
BEFORE UPDATE ON individuos
FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_registros_updated_at
BEFORE UPDATE ON registros
FOR EACH ROW EXECUTE FUNCTION set_updated_at();
