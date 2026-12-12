using System.Windows.Controls;

namespace Kvazar
{
    public partial class FilmsControl : UserControl // Пользовательский интерфейс для карточки Фильма
    {
        public string uid { get; set; }
        public string name { get; set; }
        public string description { get; set; }
        public string genre { get; set; }
        public string poster { get; set; }
        public int duration { get; set; }
        public string ageLimit { get; set; }
        public string trailer { get; set; }
        public FilmsControl(Films films)
        {
            InitializeComponent();
            uid = films.uid;
            name = films.name;
            description = films.description;
            genre = films.genre;
            poster = films.poster;
            duration = films.duration;
            ageLimit = films.ageLimit;
            trailer = films.trailer;
        }
    }
}
