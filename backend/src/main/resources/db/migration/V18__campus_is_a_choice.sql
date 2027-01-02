-- Os cursos de exemplo saíam no certificado como ofertados por um campus do IFPR
UPDATE curso
SET campus_id = NULL
WHERE nome IN ('Python: aula de exemplo', 'JavaScript: aula de exemplo', 'MySQL: aula de exemplo');

-- Os campi da V6 só fazem sentido no IFPR. Os que nenhum curso usa saem dos formulários; o administrador pode reativar.
UPDATE campus
SET visivel = FALSE
WHERE nome IN ('IFPR - Campus Foz do Iguaçu', 'IFPR - Campus Curitiba', 'IFPR - Campus Londrina',
               'IFPR - Campus Cascavel', 'IFPR - Campus Paranaguá')
  AND NOT EXISTS (SELECT 1 FROM curso c WHERE c.campus_id = campus.id);
