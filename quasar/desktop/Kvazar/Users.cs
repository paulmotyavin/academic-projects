using Newtonsoft.Json;

namespace Kvazar
{
    public class Users // Модель пользователей
    {
        public string uid { get; set; }
        public string surname { get; set; }
        public string name { get; set; }
        public string dateBirth { get; set; }
        public string email { get; set; }
        public string phone { get; set; }
        public string loginDetailsUid { get; set; }
        [JsonIgnore]
        public string role { get; set; }
        [JsonIgnore]
        public string person => $"{surname} {name} - {role}";

    }
}
