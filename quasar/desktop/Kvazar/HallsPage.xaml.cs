using System.Windows.Controls;
using System.Windows.Input;

namespace Kvazar
{
    public partial class HallsPage : Page // Страница для отображения залов
    {
        public HallsPage()
        {
            InitializeComponent();
        }
        // Событие нажатия на карточку зала для отображения подробной информации
        private void Border_MouseLeftButtonDown(object sender, MouseButtonEventArgs e)
        {
            if (e.ClickCount == 2)
            {
                Border btn = (Border)sender;
                int number;
                if (btn.Name == "first") number = 1;
                else if (btn.Name == "second") number = 2;
                else if (btn.Name == "third") number = 3;
                else if (btn.Name == "fourth") number = 4;
                else if (btn.Name == "fifth") number = 5;
                else number = 6;
                if (App.IsInternetAvailable())
                {
                    HallDialog hallDialog = new HallDialog(number);
                    hallDialog.ShowDialog(); // Отображение соответствующего окна
                }
                else new ConnectionDialog().ShowDialog();
            }
        }
    }
}
