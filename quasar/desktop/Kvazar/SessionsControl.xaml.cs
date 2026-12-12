using System.Windows.Controls;

namespace Kvazar
{
    public partial class SessionsControl : UserControl // Пользовательский интерфейс пользователей
    {
        public string uid { get; set; }
        public string date { get; set; }
        public string time { get; set; }
        public string number { get; set; }
        public string name { get; set; }
        public SessionsControl(Sessions session, Halls hall, Films film)
        {
            InitializeComponent();
            uid = session.uid;
            date = session.date;
            time = session.time;
            number = "Зал №" + hall.number;
            name = film.name;
        }
    }
}
