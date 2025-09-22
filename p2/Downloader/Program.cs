using System.Collections.Concurrent;

public class Downloader
{
    private static readonly HttpClient httpClient = new HttpClient();
    private static ConcurrentBag<string> cache = new ConcurrentBag<string>();

    public static async Task Main(string[] args)
    {   
        httpClient.Timeout = TimeSpan.FromSeconds(2);
        string baseUrl = Environment.GetEnvironmentVariable("SERVICE_ENDPOINT") ?? "";
        if(baseUrl == "") {
            throw new Exception("baseURL not defined");
        }
        
        var downloadTasks = new List<Task>();
        for (int i = 0; i < 10; i++)
        {
            downloadTasks.Add(DownloadAsync(baseUrl + i));
        }

        Console.WriteLine("Downloads started");
        
        try
        {
            await Task.WhenAll(downloadTasks);
        }
        catch (Exception ex)
        {
            Console.WriteLine($"error during execution: {ex.Message}");
        }

        Console.WriteLine("Tamanho final do cache: " + cache.Count);
    }

    private static async Task DownloadAsync(string url)
    {
        var data = await httpClient.GetStringAsync(url);
        cache.Add(data);
    }
}