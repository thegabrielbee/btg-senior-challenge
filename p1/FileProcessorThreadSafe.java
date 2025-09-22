import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;

public class FileProcessorThreadSafe {

    record FileCordinates(long start, long end) {}
    record FileInfo(long fileSize, long partSize, int nThreads) {}

    private static final int MAX_NUM_THREADS = 5;
    private static final long MAX_BYTES_PER_THREAD = 200;
    private static final String FILE_PATH = "data.txt";

    public static void main(String[] args) {
        List<Future<List<String>>> futureResults = new ArrayList<>();

        FileInfo fileInfo;
        try {
            fileInfo = getFileInfo(FILE_PATH);
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }
        
        ExecutorService executor = Executors.newFixedThreadPool(fileInfo.nThreads);
        System.out.println("Iniciando processamento com " + fileInfo.nThreads + " threads");

        for (int i = 0; i < fileInfo.nThreads; i++) {
            FileCordinates fc = getFileCordinates(i, fileInfo.partSize, fileInfo.fileSize, fileInfo.nThreads);
            Callable<List<String>> task = new FilePartProcessor(FILE_PATH, fc.start, fc.end);
            futureResults.add(executor.submit(task));
        }

        List<String> finalResultList = new ArrayList<>();
        try {
            for (Future<List<String>> future : futureResults) {
                finalResultList.addAll(future.get());
            }
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }

        executor.shutdown();
        try {
            if (!executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
        
        System.out.println("\n==============================================");
        System.out.println("Processamento paralelo finalizado.");
        System.out.println("Total de linhas processadas: " + finalResultList.size());
        System.out.println("==============================================");
    }

    // calcula as cordenadas que a thread tera acesso no arquivo
    public static FileCordinates getFileCordinates(int i, long partSize, long fileSize, int nThread) {
        long start = i * partSize;
        long end = (i == nThread - 1) ? fileSize : (i + 1) * partSize;
        return new FileCordinates(start, end);
    }

    public static FileInfo getFileInfo(String path) throws Exception{
        File file = new File(path);
        if (!file.exists()) {
            throw new Exception("arquivo nao encontrado");
        }

        if (file.length() == 0) {
            throw new Exception("arquivo vazio");
        }

        long fileSize = file.length();
        int nThreads = getnThreadsum(fileSize);
        long partSize = fileSize / nThreads;
        return new FileInfo(fileSize, partSize, nThreads);
    }

    // calcula a quantidade de threads necessarias
    // para realizar o processamento do arquivo
    // * A melhor forma de decidir este numero e se baseado a equacao no profiling de producao!
    public static int getnThreadsum(long filesize) {
        return (int) Math.max(1, Math.min(MAX_NUM_THREADS, Math.ceil(filesize / MAX_BYTES_PER_THREAD)));
    }
}