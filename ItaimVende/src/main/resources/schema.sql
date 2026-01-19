    -- =======================================================
-- 1. TABELAS PRINCIPAIS (Sua Base Atual Completa)
-- =======================================================

-- TABELA DE USUÁRIOS
DROP TABLE IF EXISTS usuario;
CREATE TABLE usuario (
    id INTEGER PRIMARY KEY AUTOINCREMENT,

    -- Dados Pessoais
    nome VARCHAR(255) NOT NULL,
    data_nascimento DATE,
    cpf VARCHAR(14) UNIQUE,

    -- Contato e Localização
    email VARCHAR(255) UNIQUE NOT NULL,
    telefone VARCHAR(20) UNIQUE,
    cidade VARCHAR(100),
    bairro VARCHAR(100),

    -- Login e Segurança
    username VARCHAR(50) UNIQUE,
    senha VARCHAR(255) NOT NULL,

    -- Perfil e Controle
    foto_perfil TEXT,
    is_admin BOOLEAN DEFAULT 0, -- 1 = Admin
    ativo BOOLEAN DEFAULT 0,

    -- Tokens
    token_verificacao VARCHAR(255),
    token_redefinicao_senha VARCHAR(255),
    token_expiracao DATETIME,
    criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- TABELA DE CATEGORIAS
DROP TABLE IF EXISTS categoria;
CREATE TABLE categoria (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL UNIQUE,
    tipo TEXT NOT NULL -- 'PRODUTO' ou 'SERVICO'
);

INSERT OR IGNORE INTO categoria (nome, tipo) VALUES
('Eletrônicos', 'PRODUTO'),
('Moda e beleza', 'PRODUTO'),
('Móveis', 'PRODUTO'),
('Casa, Decoração e Utensílios', 'PRODUTO'),
('Informática', 'PRODUTO'),
('Eletro', 'PRODUTO'),
('Animais de estimação', 'PRODUTO'),
('Artigos infantis', 'PRODUTO'),
('Esportes e Fitness', 'PRODUTO'),
('Música e hobbies', 'PRODUTO'),
('Games', 'PRODUTO'),
('Comércio', 'PRODUTO'),
('Escritório e Home Office', 'PRODUTO'),
('Materiais de Construção', 'PRODUTO'),
('Áudio', 'PRODUTO'),
('TVs e vídeo', 'PRODUTO'),
('Agro e indústria', 'PRODUTO'),
('Câmeras e Drones', 'PRODUTO'),
('Serviços domésticos', 'SERVICO'),
('Babá', 'SERVICO'),
('Eventos / Festas', 'SERVICO'),
('Reparação / Conserto / Reforma', 'SERVICO'),
('Saúde / Beleza', 'SERVICO'),
('Informática', 'SERVICO'),
('Tradução', 'SERVICO'),
('Transporte / Mudanças', 'SERVICO'),
('Profissionais liberais', 'SERVICO'),
('Turismo', 'SERVICO'),
('Outros', 'SERVICO');

-- TABELA DE CIDADES
DROP TABLE IF EXISTS cidade;
CREATE TABLE cidade (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL UNIQUE,
    estado TEXT DEFAULT 'PI'
);

INSERT OR IGNORE INTO cidade (nome, estado) VALUES
('Paulistana', 'PI'), ('Acauã', 'PI'), ('Betânia do Piauí', 'PI'),
('Curral Novo do Piauí', 'PI'), ('Jacobina do Piauí', 'PI'), ('Queimada Nova', 'PI'),
('Patos do Piauí', 'PI'), ('Simões', 'PI'), ('Caridade do Piauí', 'PI'),
('Caldeirão Grande do Piauí', 'PI'), ('Marcolândia', 'PI'), ('Jaicós', 'PI'),
('Massapê do Piauí', 'PI'), ('Picos', 'PI'),
('Afrânio', 'PE'), ('Petrolina', 'PE');

-- TABELA DE ANÚNCIOS
DROP TABLE IF EXISTS anuncio;
CREATE TABLE anuncio (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario_id INTEGER NOT NULL,

    titulo TEXT NOT NULL,
    descricao TEXT NOT NULL,
    preco REAL,
    tipo TEXT, -- Venda, Troca, Doação

    -- AJUSTE: Mudamos de ID para VARCHAR para corrigir o erro "column not found"
    -- O Java está enviando o Nome (ex: "Eletrônicos"), não o ID.
    categoria VARCHAR(100),
    cidade VARCHAR(100),

    -- Localização Específica do Item
    bairro TEXT,
    estado TEXT DEFAULT 'PI',
    contato TEXT,

    -- Status e Estatísticas
    visualizacoes INTEGER DEFAULT 0,
    status VARCHAR(20) DEFAULT 'EM_ANALISE', -- EM_ANALISE, ATIVO, VENDIDO, PAUSADO, REJEITADO
    ativo BOOLEAN DEFAULT TRUE,

    criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
    -- Removemos as FKs de categoria/cidade pois agora salvamos o nome direto
);

-- TABELA DE IMAGENS
-- AJUSTE: Nome alterado para PLURAL (imagens_anuncio) pois é o que o erro do Java pede
DROP TABLE IF EXISTS imagens_anuncio;
DROP TABLE IF EXISTS imagem_anuncio; -- Garante limpeza da antiga
CREATE TABLE imagens_anuncio (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    anuncio_id INTEGER NOT NULL,
    foto_base64 TEXT NOT NULL,
    e_principal BOOLEAN DEFAULT 0,
    FOREIGN KEY (anuncio_id) REFERENCES anuncio(id) ON DELETE CASCADE
);

-- TABELA DE FAVORITOS
DROP TABLE IF EXISTS favoritos;
CREATE TABLE favoritos (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario_id INTEGER NOT NULL,
    anuncio_id INTEGER NOT NULL,
    data_favoritado TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    UNIQUE(usuario_id, anuncio_id),
    FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE,
    FOREIGN KEY (anuncio_id) REFERENCES anuncio(id) ON DELETE CASCADE
);

-- TABELA DE CHAT
DROP TABLE IF EXISTS mensagem;
CREATE TABLE mensagem (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    remetente_id INTEGER NOT NULL,
    destinatario_id INTEGER NOT NULL,
    anuncio_id INTEGER,
    conteudo TEXT NOT NULL,
    lida BOOLEAN DEFAULT 0,
    enviada_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (remetente_id) REFERENCES usuario(id),
    FOREIGN KEY (destinatario_id) REFERENCES usuario(id),
    FOREIGN KEY (anuncio_id) REFERENCES anuncio(id)
);

-- TABELA DE AVALIAÇÕES
DROP TABLE IF EXISTS avaliacao;
CREATE TABLE avaliacao (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    avaliador_id INTEGER NOT NULL,
    avaliado_id INTEGER NOT NULL,
    anuncio_id INTEGER,
    nota INTEGER CHECK(nota >= 1 AND nota <= 5),
    comentario TEXT,
    data_avaliacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (avaliador_id) REFERENCES usuario(id),
    FOREIGN KEY (avaliado_id) REFERENCES usuario(id)
);

-- TABELA DE HISTÓRICO DE MODERAÇÃO
DROP TABLE IF EXISTS historico_moderacao;
CREATE TABLE historico_moderacao (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    anuncio_id INTEGER NOT NULL,
    admin_id INTEGER NOT NULL,
    acao VARCHAR(50) NOT NULL, -- 'APROVADO', 'REJEITADO'
    motivo TEXT,
    data_acao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (anuncio_id) REFERENCES anuncio(id) ON DELETE CASCADE,
    FOREIGN KEY (admin_id) REFERENCES usuario(id)
);

-- TABELA DE DENÚNCIAS
DROP TABLE IF EXISTS denuncia;
CREATE TABLE denuncia (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    denunciante_id INTEGER NOT NULL,
    anuncio_id INTEGER NOT NULL,
    motivo VARCHAR(50) NOT NULL,
    descricao TEXT,
    status VARCHAR(20) DEFAULT 'PENDENTE',
    data_denuncia TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (denunciante_id) REFERENCES usuario(id),
    FOREIGN KEY (anuncio_id) REFERENCES anuncio(id)
);

-- =======================================================
-- 2. NOVAS TABELAS ÚTEIS (Adições de Valor)
-- =======================================================

-- TABELA DE NOTIFICAÇÕES (Engajamento)
DROP TABLE IF EXISTS notificacao;
CREATE TABLE notificacao (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario_id INTEGER NOT NULL,
    titulo VARCHAR(100) NOT NULL,
    mensagem TEXT NOT NULL,
    tipo VARCHAR(50), -- 'MENSAGEM', 'SISTEMA', 'VENDA', 'APROVACAO'
    lida BOOLEAN DEFAULT 0,
    link_destino VARCHAR(255),
    criada_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
);

-- TABELA DE ALERTAS DE BUSCA (Retenção)
DROP TABLE IF EXISTS alerta_busca;
CREATE TABLE alerta_busca (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario_id INTEGER NOT NULL,
    termo_busca VARCHAR(100),
    categoria_id INTEGER,
    cidade_id INTEGER,
    criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
);

-- TABELA DE DESTAQUES (Monetização/VIP)
DROP TABLE IF EXISTS destaque_anuncio;
CREATE TABLE destaque_anuncio (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    anuncio_id INTEGER NOT NULL,
    tipo_destaque VARCHAR(20) NOT NULL, -- 'DIAMANTE', 'OURO', 'PRATA'
    data_inicio TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    data_fim TIMESTAMP NOT NULL,
    valor_pago REAL,
    ativo BOOLEAN DEFAULT 1,

    FOREIGN KEY (anuncio_id) REFERENCES anuncio(id) ON DELETE CASCADE
);

-- =======================================================
-- 3. OTIMIZAÇÕES DE PERFORMANCE E AUTOMAÇÃO
-- =======================================================

CREATE INDEX IF NOT EXISTS idx_anuncio_busca ON anuncio(titulo);
-- Ajustado para as colunas de texto novas
CREATE INDEX IF NOT EXISTS idx_anuncio_filtros ON anuncio(categoria, cidade, status);
CREATE INDEX IF NOT EXISTS idx_mensagem_chat ON mensagem(remetente_id, destinatario_id);
CREATE INDEX IF NOT EXISTS idx_usuario_login ON usuario(email, username);


