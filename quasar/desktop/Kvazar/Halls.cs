using Newtonsoft.Json;

namespace Kvazar
{
    public class Halls // Модель залов
    {
        public string uid { get; set; }
        public int number { get; set; }
        public int rows { get; set; }
        public int places { get; set; }
        public string type { get; set; }

        [JsonIgnore]
        public string hall => $"Зал №{number}";
    }
}
