-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Tempo de geração: 08/12/2026 às 23:25
-- Versão do servidor: 10.4.32-MariaDB
-- Versão do PHP: 8.0.30

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Banco de dados: `livraria`
--

-- --------------------------------------------------------

--
-- Estrutura para tabela `autor`
--

CREATE TABLE `autor` (
  `idAutor` int(11) NOT NULL,
  `nomeAutor` varchar(45) DEFAULT NULL,
  `nacionalidade` varchar(45) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

--
-- Despejando dados para a tabela `autor`
--

INSERT INTO `autor` (`idAutor`, `nomeAutor`, `nacionalidade`) VALUES
(1, 'Oscar Wilde', 'Americano'),
(4, 'Jane Austen', 'Britanica'),
(5, 'Clarice Lispector', 'Brasileira');

-- --------------------------------------------------------

--
-- Estrutura para tabela `editora`
--

CREATE TABLE `editora` (
  `idEditora` int(11) NOT NULL,
  `nomeEditora` varchar(45) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

--
-- Despejando dados para a tabela `editora`
--

INSERT INTO `editora` (`idEditora`, `nomeEditora`) VALUES
(1, 'Rocco'),
(2, 'Martin Claret'),
(3, 'Letras');

-- --------------------------------------------------------

--
-- Estrutura para tabela `emprestimo`
--

CREATE TABLE `emprestimo` (
  `id_Emprestimo` int(11) NOT NULL,
  `dataEmprestimo` date DEFAULT NULL,
  `dataDevolucao` date DEFAULT NULL,
  `status` varchar(45) DEFAULT NULL,
  `usuario_idUsuario` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

--
-- Despejando dados para a tabela `emprestimo`
--

INSERT INTO `emprestimo` (`id_Emprestimo`, `dataEmprestimo`, `dataDevolucao`, `status`, `usuario_idUsuario`) VALUES
(1, '2026-12-07', '2026-12-18', 'Emprestado', 5),
(2, '2026-12-07', '2026-12-12', 'Emprestado', 1),
(3, '2026-12-08', '2026-12-16', 'Emprestado', 4);

-- --------------------------------------------------------

--
-- Estrutura para tabela `livro`
--

CREATE TABLE `livro` (
  `idLivro` int(11) NOT NULL,
  `titulo` varchar(45) DEFAULT NULL,
  `anoPublicacao` int(11) DEFAULT NULL,
  `quantidade` int(11) DEFAULT NULL,
  `editora_idEditora` int(11) NOT NULL,
  `autor_idAutor` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

--
-- Despejando dados para a tabela `livro`
--

INSERT INTO `livro` (`idLivro`, `titulo`, `anoPublicacao`, `quantidade`, `editora_idEditora`, `autor_idAutor`) VALUES
(1, 'Diário de Dorian Gray', 2007, 0, 1, 1),
(2, 'Orgulho e Preconceito', 2008, 1, 2, 4),
(3, 'A hora da estrela', 2001, 2, 3, 5);

-- --------------------------------------------------------

--
-- Estrutura para tabela `livro_has_emprestimo`
--

CREATE TABLE `livro_has_emprestimo` (
  `livro_idLivro` int(11) NOT NULL,
  `emprestimo_idEmprestimo` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

--
-- Despejando dados para a tabela `livro_has_emprestimo`
--

INSERT INTO `livro_has_emprestimo` (`livro_idLivro`, `emprestimo_idEmprestimo`) VALUES
(1, 1),
(2, 2),
(3, 3);

-- --------------------------------------------------------

--
-- Estrutura para tabela `usuario`
--

CREATE TABLE `usuario` (
  `idUsuario` int(11) NOT NULL,
  `nomeUsuario` varchar(45) DEFAULT NULL,
  `cpfUsuario` char(11) DEFAULT NULL,
  `emailUsuario` varchar(45) DEFAULT NULL,
  `telefoneUsuario` varchar(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

--
-- Despejando dados para a tabela `usuario`
--

INSERT INTO `usuario` (`idUsuario`, `nomeUsuario`, `cpfUsuario`, `emailUsuario`, `telefoneUsuario`) VALUES
(1, 'helen', '4444', 'helen@testeedit', '444'),
(4, 'anne', '243', 'dgh', '23'),
(5, 'marianna', '12', 'fdg', '11'),
(7, 'emilly', '123123', 'emilly@emilly', '676767'),
(9, 'Sophia', '1232', 'sophia@teste', '1234'),
(10, 'elaine', '1234', 'elaine@teste', '3456');

--
-- Índices para tabelas despejadas
--

--
-- Índices de tabela `autor`
--
ALTER TABLE `autor`
  ADD PRIMARY KEY (`idAutor`);

--
-- Índices de tabela `editora`
--
ALTER TABLE `editora`
  ADD PRIMARY KEY (`idEditora`);

--
-- Índices de tabela `emprestimo`
--
ALTER TABLE `emprestimo`
  ADD PRIMARY KEY (`id_Emprestimo`),
  ADD KEY `fk_emprestimo_usuario1_idx` (`usuario_idUsuario`);

--
-- Índices de tabela `livro`
--
ALTER TABLE `livro`
  ADD PRIMARY KEY (`idLivro`),
  ADD KEY `fk_livro_editora_idx` (`editora_idEditora`),
  ADD KEY `fk_livro_autor1_idx` (`autor_idAutor`);

--
-- Índices de tabela `livro_has_emprestimo`
--
ALTER TABLE `livro_has_emprestimo`
  ADD PRIMARY KEY (`livro_idLivro`,`emprestimo_idEmprestimo`),
  ADD KEY `fk_livro_has_emprestimo_emprestimo1_idx` (`emprestimo_idEmprestimo`),
  ADD KEY `fk_livro_has_emprestimo_livro1_idx` (`livro_idLivro`);

--
-- Índices de tabela `usuario`
--
ALTER TABLE `usuario`
  ADD PRIMARY KEY (`idUsuario`);

--
-- AUTO_INCREMENT para tabelas despejadas
--

--
-- AUTO_INCREMENT de tabela `autor`
--
ALTER TABLE `autor`
  MODIFY `idAutor` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT de tabela `editora`
--
ALTER TABLE `editora`
  MODIFY `idEditora` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT de tabela `emprestimo`
--
ALTER TABLE `emprestimo`
  MODIFY `id_Emprestimo` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT de tabela `livro`
--
ALTER TABLE `livro`
  MODIFY `idLivro` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT de tabela `usuario`
--
ALTER TABLE `usuario`
  MODIFY `idUsuario` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- Restrições para tabelas despejadas
--

--
-- Restrições para tabelas `emprestimo`
--
ALTER TABLE `emprestimo`
  ADD CONSTRAINT `fk_emprestimo_usuario1` FOREIGN KEY (`usuario_idUsuario`) REFERENCES `usuario` (`idUsuario`);

--
-- Restrições para tabelas `livro`
--
ALTER TABLE `livro`
  ADD CONSTRAINT `fk_livro_autor1` FOREIGN KEY (`autor_idAutor`) REFERENCES `autor` (`idAutor`),
  ADD CONSTRAINT `fk_livro_editora` FOREIGN KEY (`editora_idEditora`) REFERENCES `editora` (`idEditora`);

--
-- Restrições para tabelas `livro_has_emprestimo`
--
ALTER TABLE `livro_has_emprestimo`
  ADD CONSTRAINT `fk_livro_has_emprestimo_emprestimo1` FOREIGN KEY (`emprestimo_idEmprestimo`) REFERENCES `emprestimo` (`id_Emprestimo`),
  ADD CONSTRAINT `fk_livro_has_emprestimo_livro1` FOREIGN KEY (`livro_idLivro`) REFERENCES `livro` (`idLivro`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
