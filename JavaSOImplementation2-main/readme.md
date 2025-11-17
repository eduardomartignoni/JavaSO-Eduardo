Sistema Operacional com:
Gerente de Memória (Paginação -> Tamanho da página atual = 8)
Gerente de Processos (atualmente quando um processo termina esta deletando a referência mas continua na memória por propósito de debug, para desalocar da memória habilitar a flag deleteProcess no gerente de processos)
Escalonador Round Robin (6 instruções)

Gerenciamento de IO (ao digitar 5 no console é possível responder pedido de IO)
Memória Virtual (pageFault simples e swap)

Detalhe de implementação -> O primeiro frame da memória principal vai ser alocado pelo NOP, portanto o próprio swap ignora o primeiro frame e o tamanho real de memória primaria disponível é TamanhoMemoria - TamanhoPagina, sendo assim atualmente está com 48-8 = 40 de memória disponível para processos do usuário.

#Testes condizentes com o T2

##Gerente de IO, page fault simples e swap:
Cria novo programa (input 0)
fibonacciRead (input 5)
Primeiro tenta chamar syscall mas da pageFault pois página 55 não está na memória principal e passa para rotina de tratamento
Depois de carregar a página processo volta pro escalonador, chamando a syscall novamente nesta próxima instrução, desta vez com êxito
Processo fica bloqueado e pedido de console é adicionado à fila
Responder pedido de console (input 5)
Redireciona scanner para o console e permite mandar um número
Salva o número no endereço de memória
Sinaliza cpu do retorno de IO
Escalona normalemnte
Detalhe este teste mostra -> PageFault simples (antes do syscall e em outros casos onde ocorre o incremento do PC com a troca de página),
PageFault com swap (a memória tem 40 palavras livres já que as outras 8 estão para o NOP, já o programa tem mais de 50 precisando executar swap com FIFO)
GerenteIO (faz o syscall logo no começo do programa quando tiver a página de escrita disponível) 