import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

/*
 * Classe destinada a realizar a leitura de uma
 * particao especifica do arquivo
*/
public class FilePartProcessor implements Callable<List<String>> {

    private final String filePath;
    private final long startOffset;
    private final long endOffset;

    public FilePartProcessor(String filePath, long startOffset, long endOffset) {
        this.filePath = filePath;
        this.startOffset = startOffset;
        this.endOffset = endOffset;
    }

    @Override
    public List<String> call() throws Exception {
        List<String> processedLines = new ArrayList<>();

        // Resource Management baseado em escopo para evitar vazamento de memoria
        // e ou utilizacoes indevidas do arquivo
        try (RandomAccessFile file = new RandomAccessFile(filePath, "r")) {
            file.seek(startOffset);

            // Valida se caimos no meio de alguma linha que nao representa 
            // a particao da thread.
            // Isto ocorre pois estamos orientando o cursor pela quantidade
            // de bytes e nao pela quantidade de linhas. Desta forma nao 
            // precisamos ler todo o arquivo para particiona-los entre as threads
            if (startOffset > 0) {
                file.seek(startOffset - 1);
                if (file.read() != '\n') {
                    file.readLine();
                }
            }
            while (file.getFilePointer() < endOffset) {
                String line = file.readLine();
                if (line == null) {
                    break;
                }
                processedLines.add(line.toUpperCase());
            }
        }
        
        System.out.println(Thread.currentThread().getName() + " processou " + processedLines.size() + " linhas");
        return processedLines;
    }
}