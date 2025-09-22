Part 1 – Java Snippet (java 17)
### thread safety
- Todas as threads estao acessando um recurso compartilhado (para armazenamento das linhas) sem suporte para multiplas threads, deixando o seu estado inconsistente apos a execucao
- E possivel otimizar ainda mais a performance do processamento, fazendo uma sincronia nao bloqueante a cada interacao com futureResults. De forma que cada processo tera suas propria memoria para armazenar seus dados e apenas compartilhar seu estado com a thread principal no final de seu processamento
- E possivel otimizar ainda mais a performace do processamento, utilizando algumas estrategias de acesso ao disco/buffer mais eficientes. * Referencia ao desafia das 1 bilhao de linhas 

### resource management
- Todos os executores estao acessando o arquivo concorrentemente, o que pode levar a problemas de blocking
- Todos as threads estao lendo as mesmas particoes do arquivo. O que faz com que o resultado seja replicado N vezes (sendo N o numero de thread) desperdicando tempo de processamento
- O looping que inicia a mesma tarefa 10 vezes sem necessidade visto que o processamento realizado e o mesmo e o arquivo e o acesso ao disco e realizado em todas as execucoes

### asynchronous execution
- O programa e finalizado sem aguardar a execucao de todas as threads, desta forma deixando-o inconsistente 

### clean coding practices
- Utilizacao de 5 threads sem referencia do motivo deste numero ter sido definido. Ao definir a quantidade de thread que irao realizar determinado processamento, e necessario ter um profiling documentando os testes realizados com dados, recursos de hardware e throughput semelhantes ao de ambiente produtivo
- Nao e ideal permitir que determinadas areas realizem processos fora de seu contexto ou que nao deixem claro sua utilizacao. Como a falta de referencia a um profiling (utilizandop ferramentas como flamegraph) que explique o motivo da utilizacao de 5 threads, o motivo do looping acionando o executor 10 vezes e um tratamento de excecao pouco objetivo e descritivo 
--- 

Part 2 – C# (sdk) Snippet 
### bugs
- Site requisitado nao existe
- Execucao indeterminada (vazamento de memoria) devido a falta de configuracao de timout no http client

### concurrency issues
- O programa e finalizado sem aguardar a execucao de todas as threads, desta forma deixando-o inconsistente 
- O cache esta sendo compartilhado entre threads porem este nao e thread-safe 

### inefficiencies
- A implementacao realiza chamadas independentes de forma sincrona, fazendo com que o tempo de processamento seja acrescido desnecessariamente
- Esta sendo iniciado um novo client para cada chamada da implementacao de download

### bad practices
- O endpoint do servico esta hardcoded, prejudicando possiveis manutencoes do time responsavel por este. O ideial e que este seja sempre armazenado como uma variavel de ambiente
- Nao existe estrategia de resiliencia na utilizacao do client (retries, timeout, fallbacks)