using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace Kvazar
{
    public class Films // Модель фильмов
    {
        public string uid { get; set; }
        public string name { get; set; }
        public string description { get; set; }
        public string genre { get; set; }
        public string poster { get; set; }
        public int duration { get; set; }
        public string ageLimit { get; set; }
        public string trailer { get; set; }
    }
}
