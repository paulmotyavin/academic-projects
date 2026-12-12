using System.Windows;

namespace Kvazar
{
    public partial class ConnectionDialog : Window // Диалоговое окно с уведомлением об отсутствии интернета
    {
        public ConnectionDialog()
        {
            InitializeComponent();
        }
        // метод закрытия диалогового окна
        private void CloseBtn_Click(object sender, RoutedEventArgs e)
        {
            this.Close();
        }
    }
}
